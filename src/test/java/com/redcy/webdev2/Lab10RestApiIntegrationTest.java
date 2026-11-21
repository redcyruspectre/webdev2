package com.redcy.webdev2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.redcy.webdev2.controller.PetController;
import com.redcy.webdev2.repository.PetRepository;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "manager-test", roles = "CLINIC_MANAGER")
class Lab10RestApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PetRepository petRepository;

    @Test
    void task2_getAllAndGetByIdAndNotFound() throws Exception {
        MvcResult allRes = mockMvc.perform(get("/api/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").isNumber())
                .andExpect(jsonPath("$.content[0].owner").doesNotExist())
                .andExpect(jsonPath("$.content[0].appointments").doesNotExist())
                .andReturn();
        System.out.println("[LAB10_GET_ALL_200] " + allRes.getResponse().getContentAsString());

        MvcResult oneRes = mockMvc.perform(get("/api/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andReturn();
        System.out.println("[LAB10_GET_ONE_200] " + oneRes.getResponse().getContentAsString());

        mockMvc.perform(get("/api/pets/99999"))
                .andExpect(status().isNotFound());
        System.out.println("[LAB10_GET_MISSING_404] status=404");
    }

    @Test
    void task3_4_5_milestone3FullSmokeCheckAndConflictAndDoubleDelete() throws Exception {
        // Step 1: POST -> 201 Created + Location header
        String createPayload = """
                {
                  "microchipNumber": "MC-2026-M3-100",
                  "name": "Biscuit",
                  "species": "Dog",
                  "breed": "Corgi"
                }
                """;
        MvcResult postRes = mockMvc.perform(post("/api/pets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Biscuit"))
                .andReturn();
        String location = postRes.getResponse().getHeader("Location");
        System.out.println("[LAB10_POST_201] Location=" + location + " body=" + postRes.getResponse().getContentAsString());

        Long newId = petRepository.findAll().stream()
                .filter(p -> "MC-2026-M3-100".equals(p.getMicrochipNumber()))
                .findFirst().orElseThrow().getId();
        assertThat(location).endsWith("/api/pets/" + newId);

        // Task 5: Duplicate microchip -> 409 Conflict
        MvcResult conflictRes = mockMvc.perform(post("/api/pets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("A pet with microchip number 'MC-2026-M3-100' already exists."))
                .andReturn();
        System.out.println("[LAB10_CONFLICT_409] " + conflictRes.getResponse().getContentAsString());

        // Step 2: GET by new ID -> 200 OK
        MvcResult getNewRes = mockMvc.perform(get("/api/pets/" + newId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.microchipNumber").value("MC-2026-M3-100"))
                .andReturn();
        System.out.println("[LAB10_SMOKE_GET_200] " + getNewRes.getResponse().getContentAsString());

        // Step 3: PUT -> 200 OK (full replacement)
        String putPayload = """
                {
                  "microchipNumber": "MC-2026-M3-100",
                  "name": "Biscuit Prime",
                  "species": "Dog",
                  "breed": "Pembroke Welsh Corgi"
                }
                """;
        MvcResult putRes = mockMvc.perform(put("/api/pets/" + newId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Biscuit Prime"))
                .andExpect(jsonPath("$.breed").value("Pembroke Welsh Corgi"))
                .andReturn();
        System.out.println("[LAB10_PUT_200] " + putRes.getResponse().getContentAsString());

        // Step 4: PATCH -> 200 OK (only breed changes; name, species, microchipNumber stay unchanged)
        String patchPayload = """
                {
                  "breed": "Cardigan Welsh Corgi"
                }
                """;
        MvcResult patchRes = mockMvc.perform(patch("/api/pets/" + newId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Biscuit Prime"))
                .andExpect(jsonPath("$.species").value("Dog"))
                .andExpect(jsonPath("$.microchipNumber").value("MC-2026-M3-100"))
                .andExpect(jsonPath("$.breed").value("Cardigan Welsh Corgi"))
                .andReturn();
        System.out.println("[LAB10_PATCH_200] " + patchRes.getResponse().getContentAsString());

        // Step 5: DELETE -> 204 No Content, second DELETE -> 404 Not Found
        mockMvc.perform(delete("/api/pets/" + newId).with(csrf()))
                .andExpect(status().isNoContent());
        System.out.println("[LAB10_DELETE_1_204] deletedId=" + newId);

        mockMvc.perform(delete("/api/pets/" + newId).with(csrf()))
                .andExpect(status().isNotFound());
        System.out.println("[LAB10_DELETE_2_404] secondDeleteId=" + newId);

        // Step 6: GET deleted ID -> 404 Not Found
        mockMvc.perform(get("/api/pets/" + newId))
                .andExpect(status().isNotFound());
        System.out.println("[LAB10_SMOKE_GET_DELETED_404] deletedId=" + newId);
    }

    @Test
    void task5_controllerSignaturesContainZeroJpaEntities() {
        for (Method m : PetController.class.getDeclaredMethods()) {
            assertThat(m.getGenericReturnType().getTypeName())
                    .doesNotContain("com.redcy.webdev2.model.");
            for (var p : m.getGenericParameterTypes()) {
                assertThat(p.getTypeName())
                        .doesNotContain("com.redcy.webdev2.model.");
            }
        }
        System.out.println("[LAB10_DTO_AUDIT] Zero JPA entity types in PetController signatures!");
    }
}
