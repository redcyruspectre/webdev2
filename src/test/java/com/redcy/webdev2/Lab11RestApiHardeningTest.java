package com.redcy.webdev2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "manager-test", roles = "CLINIC_MANAGER")
class Lab11RestApiHardeningTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void task1_and_2_validationErrorsReturn400WithErrorResponseShape() throws Exception {
        String invalidPayload = """
                {
                  "microchipNumber": "",
                  "name": "A",
                  "species": "",
                  "age": -3,
                  "ownerEmail": "not-an-email"
                }
                """;
        MvcResult res = mockMvc.perform(post("/api/pets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(4)))
                .andReturn();
        System.out.println("[LAB11_TASK1_2_400] " + res.getResponse().getContentAsString());
    }

    @Test
    void task2_notFoundReturns404WithErrorResponseShape() throws Exception {
        MvcResult res = mockMvc.perform(get("/api/pets/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Pet not found with id: 99999"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andReturn();
        System.out.println("[LAB11_TASK2_404] " + res.getResponse().getContentAsString());
    }

    @Test
    void task3_corsPreflightReturnsAllowOriginHeader() throws Exception {
        MvcResult res = mockMvc.perform(options("/api/pets")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"))
                .andReturn();
        System.out.println("[LAB11_TASK3_CORS] Allow-Origin="
                + res.getResponse().getHeader("Access-Control-Allow-Origin")
                + " Allow-Methods=" + res.getResponse().getHeader("Access-Control-Allow-Methods")
                + " Allow-Credentials=" + res.getResponse().getHeader("Access-Control-Allow-Credentials"));
    }

    @Test
    void task4_paginationFilteringAndMaxSizeCap() throws Exception {
        // Paginated & sorted
        MvcResult paged = mockMvc.perform(get("/api/pets")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sort", "name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").isNumber())
                .andExpect(jsonPath("$.totalPages").isNumber())
                .andExpect(jsonPath("$.size").value(5))
                .andReturn();
        System.out.println("[LAB11_TASK4_PAGED] " + paged.getResponse().getContentAsString());

        // Filtered by species
        MvcResult filtered = mockMvc.perform(get("/api/pets")
                        .param("species", "Dog"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].species").value("Dog"))
                .andReturn();
        System.out.println("[LAB11_TASK4_FILTERED] " + filtered.getResponse().getContentAsString());

        // Max size cap: requesting size=999 must be capped at 100
        MvcResult capped = mockMvc.perform(get("/api/pets")
                        .param("size", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100))
                .andReturn();
        assertThat(capped.getResponse().getContentAsString()).contains("\"size\":100");
        System.out.println("[LAB11_TASK4_CAPPED] " + capped.getResponse().getContentAsString());
    }
}
