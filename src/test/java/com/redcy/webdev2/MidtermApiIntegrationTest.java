package com.redcy.webdev2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.lang.reflect.Method;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.redcy.webdev2.controller.CategoryController;
import com.redcy.webdev2.controller.ProductController;
import com.redcy.webdev2.repository.CategoryRepository;
import com.redcy.webdev2.repository.ProductRepository;

@SpringBootTest
@AutoConfigureMockMvc
class MidtermApiIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private ProductRepository productRepository;

    @BeforeEach
    void cleanDb() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void fullMidtermEndToEndWorkflow() throws Exception {
        // 1. POST /api/categories -> 201 Created + Location
        MvcResult catRes = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Electronics","description":"Devices and accessories"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Electronics"))
                .andReturn();
        Long catId = categoryRepository.findByNameIgnoreCase("Electronics").orElseThrow().getId();

        // 2. Duplicate Category name -> 409 Conflict
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Electronics","description":"Duplicate"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // Second category for filtering check
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Furniture","description":"Office chairs and desks"}
                                """))
                .andExpect(status().isCreated());
        Long furnId = categoryRepository.findByNameIgnoreCase("Furniture").orElseThrow().getId();

        // 3. POST /api/products -> 201 Created (defaults to ACTIVE)
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Mechanical Keyboard","sku":"PROD-101","price":3200.00,"stockQuantity":15,"categoryId":%d}
                                """.formatted(catId)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.categoryName").value("Electronics"));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"27-inch Monitor","sku":"PROD-102","price":12500.00,"stockQuantity":8,"categoryId":%d}
                                """.formatted(catId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ergonomic Chair","sku":"FURN-201","price":8900.00,"stockQuantity":5,"categoryId":%d}
                                """.formatted(furnId)))
                .andExpect(status().isCreated());

        Long prod1Id = productRepository.findBySku("PROD-101").orElseThrow().getId();

        // 4. Invalid Product payload -> 400 Bad Request with field-level errors
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"A","sku":"bad sku!","price":0,"stockQuantity":-1,"categoryId":null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(4)));

        // 5. Duplicate SKU -> 409 Conflict
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Other Keyboard","sku":"PROD-101","price":1500.00,"stockQuantity":4,"categoryId":%d}
                                """.formatted(catId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // 6. Nonexistent ID -> 404 Not Found
        mockMvc.perform(get("/api/products/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Product not found with id: 99999"));

        // 7. Paginated & sorted GET /api/products?page=0&size=2&sort=name,asc
        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("27-inch Monitor"))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        // 8. Category filter (?categoryId=...)
        mockMvc.perform(get("/api/products")
                        .param("categoryId", String.valueOf(furnId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].sku").value("FURN-201"));

        // 9. Page size cap (?size=999 -> capped at 50)
        mockMvc.perform(get("/api/products").param("size", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(50));

        // 10. Custom @Query endpoint (/api/products/status/ACTIVE)
        mockMvc.perform(get("/api/products/status/ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // 11. PUT update product -> 200 OK
        mockMvc.perform(put("/api/products/" + prod1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Mechanical Keyboard Pro","sku":"PROD-101","price":3800.00,"stockQuantity":12,"status":"DISCONTINUED","categoryId":%d}
                                """.formatted(catId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mechanical Keyboard Pro"))
                .andExpect(jsonPath("$.status").value("DISCONTINUED"));

        // 12. DELETE category that still has products -> 409 Conflict
        mockMvc.perform(delete("/api/categories/" + catId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // 13. DELETE product -> 204 No Content, then GET -> 404 Not Found
        mockMvc.perform(delete("/api/products/" + prod1Id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/products/" + prod1Id))
                .andExpect(status().isNotFound());
    }

    @Test
    void controllersNeverExposeJpaEntities() {
        for (Class<?> controller : new Class<?>[]{CategoryController.class, ProductController.class}) {
            for (Method m : controller.getDeclaredMethods()) {
                assertThat(m.getGenericReturnType().getTypeName())
                        .doesNotMatch(".*\\.model\\.(Category|Product)(\\b|>).*");
                for (var p : m.getParameterTypes()) {
                    assertThat(p.isAnnotationPresent(jakarta.persistence.Entity.class)).isFalse();
                }
            }
        }
    }
}
