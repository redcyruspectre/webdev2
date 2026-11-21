package com.redcy.webdev2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

import com.redcy.webdev2.model.Veterinarian;
import com.redcy.webdev2.repository.AppointmentRepository;
import com.redcy.webdev2.repository.VeterinarianRepository;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "manager-test", roles = "CLINIC_MANAGER")
class Week14CrudAndWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VeterinarianRepository veterinarianRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Test
    void ownerFullCrudLifecycleAndConflictRules() throws Exception {
        // 1. Validation error (400) with field-level details
        mockMvc.perform(post("/api/owners")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "fullName": "A", "phone": "123", "email": "invalid-email" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(greaterThanOrEqualTo(3)));

        // 2. Duplicate email conflict (409)
        mockMvc.perform(post("/api/owners")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "fullName": "Duplicate Maria", "phone": "0917-000-0000", "email": "maria.santos@example.com" }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // 3. Create Owner (201)
        MvcResult created = mockMvc.perform(post("/api/owners")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "fullName": "Liza Bautista", "phone": "0920-555-0199", "email": "liza.bautista@example.com" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/owners/")))
                .andExpect(jsonPath("$.fullName").value("Liza Bautista"))
                .andExpect(jsonPath("$.petCount").value(0))
                .andReturn();

        String body = created.getResponse().getContentAsString();
        Long ownerId = extractLongId(body);

        // 4. PUT full replacement (200)
        mockMvc.perform(put("/api/owners/" + ownerId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "fullName": "Liza B. Cruz", "phone": "0920-555-0200", "email": "liza.cruz@example.com" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Liza B. Cruz"))
                .andExpect(jsonPath("$.email").value("liza.cruz@example.com"));

        // 5. PATCH partial update (phone only; fullName and email preserved)
        mockMvc.perform(patch("/api/owners/" + ownerId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "phone": "0920-555-9999" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Liza B. Cruz"))
                .andExpect(jsonPath("$.phone").value("0920-555-9999"))
                .andExpect(jsonPath("$.email").value("liza.cruz@example.com"));

        // 6. DELETE unreferenced owner (204) -> subsequent GET returns 404
        mockMvc.perform(delete("/api/owners/" + ownerId).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/owners/" + ownerId))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletingOwnerWithRegisteredPetsIsRejectedWith409() throws Exception {
        mockMvc.perform(delete("/api/owners/1").with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message", containsString("registered pet")));

        mockMvc.perform(get("/api/owners/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Maria Santos"));
    }

    @Test
    void petCrudWithOwnerRelationshipPutPatchAndDeletePolicy() throws Exception {
        // 1. Create Pet linked to Owner #2 (Carlos Mendoza)
        MvcResult created = mockMvc.perform(post("/api/pets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "microchipNumber": "MC-F2-001",
                                  "name": "Biscuit",
                                  "species": "Dog",
                                  "breed": "Corgi",
                                  "age": 2,
                                  "ownerId": 2
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(2))
                .andExpect(jsonPath("$.ownerName").value("Carlos Mendoza"))
                .andExpect(jsonPath("$.ownerEmail").value("carlos.mendoza@example.com"))
                .andReturn();

        Long petId = extractLongId(created.getResponse().getContentAsString());

        // 2. PUT full replacement (reassign owner to #3 Anna Reyes)
        mockMvc.perform(put("/api/pets/" + petId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "microchipNumber": "MC-F2-001",
                                  "name": "Biscuit Jr",
                                  "species": "Dog",
                                  "breed": "Pembroke Corgi",
                                  "age": 3,
                                  "ownerId": 3
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Biscuit Jr"))
                .andExpect(jsonPath("$.ownerId").value(3))
                .andExpect(jsonPath("$.ownerName").value("Anna Reyes"));

        // 3. PATCH partial update (age only; name & owner remain unchanged)
        mockMvc.perform(patch("/api/pets/" + petId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "age": 4 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Biscuit Jr"))
                .andExpect(jsonPath("$.ownerId").value(3))
                .andExpect(jsonPath("$.age").value(4));

        // 4. DELETE pet with no appointments -> 204
        mockMvc.perform(delete("/api/pets/" + petId).with(csrf()))
                .andExpect(status().isNoContent());

        // 5. Missing ownerId returns 404
        mockMvc.perform(post("/api/pets")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "microchipNumber": "MC-F2-BAD-OWNER",
                                  "name": "Ghost",
                                  "species": "Cat",
                                  "ownerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // 6. Seeded Pet #3 (Bruno) has an appointment -> DELETE rejected with 409
        mockMvc.perform(delete("/api/pets/3").with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message", containsString("scheduled appointment")));
    }

    @Test
    void atomicAppointmentBookingCommitsBothWritesAndRollsBackOnPostWriteConflict() throws Exception {
        Veterinarian vetBefore = veterinarianRepository.findById(1L).orElseThrow();
        int initialSlots = vetBefore.getRemainingSlots();
        long initialApptCount = appointmentRepository.count();

        // 1. Validation error (400) when fields missing
        mockMvc.perform(post("/api/appointments/book")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "petId": null, "veterinarianId": null, "appointmentDate": null, "reason": "X" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(greaterThanOrEqualTo(3)));

        // 2. Success path: ONE atomic call decrements veterinarian.remainingSlots AND inserts appointment
        mockMvc.perform(post("/api/appointments/book")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "petId": 1,
                                  "veterinarianId": 1,
                                  "appointmentDate": "2026-11-22T14:30:00",
                                  "reason": "Dental cleaning and wellness check"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andExpect(jsonPath("$.consultationFee").value(650.00))
                .andExpect(jsonPath("$.remainingSlotsAfterBooking").value(initialSlots - 1));

        Veterinarian vetAfterSuccess = veterinarianRepository.findById(1L).orElseThrow();
        assertThat(vetAfterSuccess.getRemainingSlots()).isEqualTo(initialSlots - 1);
        assertThat(appointmentRepository.count()).isEqualTo(initialApptCount + 1);

        // 3. Controlled post-write rollback path:
        // Same veterinarian + same timestamp flushes Write #1 (slot decrement) then fails duplicate-slot check,
        // rolling back Write #1 atomically so remainingSlots stays unchanged.
        mockMvc.perform(post("/api/appointments/book")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "petId": 2,
                                  "veterinarianId": 1,
                                  "appointmentDate": "2026-11-22T14:30:00",
                                  "reason": "Double-booked slot rollback verification"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message", containsString("rolled back")));

        Veterinarian vetAfterRollback = veterinarianRepository.findById(1L).orElseThrow();
        assertThat(vetAfterRollback.getRemainingSlots()).isEqualTo(initialSlots - 1);
        assertThat(appointmentRepository.count()).isEqualTo(initialApptCount + 1);
    }

    private Long extractLongId(String json) {
        int idx = json.indexOf("\"id\":");
        assertThat(idx).isGreaterThanOrEqualTo(0);
        int start = idx + 5;
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        return Long.parseLong(json.substring(start, end));
    }
}
