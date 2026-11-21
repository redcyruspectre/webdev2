package com.redcy.webdev2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.redcy.webdev2.dto.CreatePetRequest;
import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.repository.PetRepository;
import com.redcy.webdev2.service.PetService;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "manager-test", roles = "CLINIC_MANAGER")
class PetControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private PetService petService;

    @Test
    void task1_seededPetsExistViaFindAll() {
        List<Pet> pets = petRepository.findAll();
        assertThat(pets).hasSizeGreaterThanOrEqualTo(5);
        System.out.println("[TASK1_FIND_ALL] count=" + pets.size() + " first=" + pets.get(0));
    }

    @Test
    void task2_fullCrudLifecycleAndStatusCodes() throws Exception {
        // 1. POST /api/pets -> 201 Created
        String createJson = """
                {
                  "microchipNumber": "MC-2026-CRUD-1",
                  "name": "Milo",
                  "species": "Dog",
                  "breed": "Beagle"
                }
                """;
        MvcResult createRes = mockMvc.perform(post("/api/pets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Milo"))
                .andReturn();
        String createBody = createRes.getResponse().getContentAsString();
        System.out.println("[TASK2_POST_201] " + createBody);

        Long createdId = petRepository.findAll().stream()
                .filter(p -> "MC-2026-CRUD-1".equals(p.getMicrochipNumber()))
                .findFirst().orElseThrow().getId();

        // 2. GET /api/pets -> 200 OK (paginated Page<PetDTO>)
        MvcResult listRes = mockMvc.perform(get("/api/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").isNumber())
                .andReturn();
        System.out.println("[TASK2_GET_ALL_200] " + listRes.getResponse().getContentAsString());

        // 3. GET /api/pets/{id} -> 200 OK
        MvcResult oneRes = mockMvc.perform(get("/api/pets/" + createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.microchipNumber").value("MC-2026-CRUD-1"))
                .andReturn();
        System.out.println("[TASK2_GET_ONE_200] " + oneRes.getResponse().getContentAsString());

        // 4. PUT /api/pets/{id} -> 200 OK
        String updateJson = """
                {
                  "microchipNumber": "MC-2026-CRUD-1",
                  "name": "Milo Jr.",
                  "species": "Dog",
                  "breed": "Beagle Mix"
                }
                """;
        MvcResult putRes = mockMvc.perform(put("/api/pets/" + createdId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Milo Jr."))
                .andExpect(jsonPath("$.breed").value("Beagle Mix"))
                .andReturn();
        System.out.println("[TASK2_PUT_200] " + putRes.getResponse().getContentAsString());

        // 5. DELETE /api/pets/{id} -> 204 No Content, then GET -> 404 Not Found
        mockMvc.perform(delete("/api/pets/" + createdId).with(csrf()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/pets/" + createdId))
                .andExpect(status().isNotFound());
        System.out.println("[TASK2_DELETE_204_AND_GET_404] deletedId=" + createdId);
    }

    @Test
    void task3_derivedAndCustomQueryEndpoints() throws Exception {
        MvcResult speciesRes = mockMvc.perform(get("/api/pets/species").param("name", "dog"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)))
                .andReturn();
        System.out.println("[TASK3_SPECIES] " + speciesRes.getResponse().getContentAsString());

        MvcResult searchRes = mockMvc.perform(get("/api/pets/search").param("keyword", "un"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)))
                .andReturn();
        System.out.println("[TASK3_SEARCH] " + searchRes.getResponse().getContentAsString());

        MvcResult distinctRes = mockMvc.perform(get("/api/pets/species-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(3)))
                .andReturn();
        System.out.println("[TASK3_SPECIES_LIST] " + distinctRes.getResponse().getContentAsString());
    }

    @Test
    void task4_transactionalBatchRollsBackEntireBatchOnDuplicateMicrochip() {
        long countBefore = petRepository.count();

        CreatePetRequest firstPet = new CreatePetRequest("MC-2026-BATCH-DUP", "GhostDog", "Dog", "Husky");
        CreatePetRequest secondPet = new CreatePetRequest("MC-2026-BATCH-DUP", "DuplicateDog", "Dog", "Pug");

        assertThatThrownBy(() -> petService.batchRegister(List.of(firstPet, secondPet)))
                .isInstanceOf(DataIntegrityViolationException.class);

        long countAfter = petRepository.count();
        boolean firstPetExists = petRepository.findByNameContainingIgnoreCase("GhostDog").size() > 0;

        System.out.println("[TASK4_ROLLBACK] countBefore=" + countBefore
                + " countAfter=" + countAfter + " firstPetSaved=" + firstPetExists);

        assertThat(countAfter).isEqualTo(countBefore);
        assertThat(firstPetExists).isFalse();
    }
}
