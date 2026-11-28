package com.redcy.webdev2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.redcy.webdev2.model.ClinicAccount;
import com.redcy.webdev2.repository.ClinicAccountRepository;
import com.redcy.webdev2.repository.PetRepository;

/**
 * Week 16 (F4) API & Security Matrix Tests — runs through the full Spring Security filter chain
 * with real session cookies and valid CSRF tokens (never disables security filters).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Week16ApiAndSecurityMatrixTest {

    private static final String MANAGER_USER = "f4_manager";
    private static final String MANAGER_PASS = "F4MgrPass#2026!";
    private static final String READER_USER = "f4_reader";
    private static final String READER_PASS = "F4RdrPass#2026!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClinicAccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PetRepository petRepository;

    @BeforeEach
    void provisionAccounts() {
        upsert(MANAGER_USER, MANAGER_PASS, "Dr. Elena Cruz", "CLINIC_MANAGER");
        upsert(READER_USER, READER_PASS, "Marco Reyes", "STAFF_READER");
    }

    private void upsert(String username, String rawPass, String fullName, String role) {
        ClinicAccount acct = accountRepository.findByUsernameIgnoreCase(username)
                .orElseGet(() -> new ClinicAccount(username, "", fullName, role));
        acct.setPasswordHash(passwordEncoder.encode(rawPass));
        acct.setFullName(fullName);
        acct.setRole(role);
        acct.setEnabled(true);
        accountRepository.save(acct);
    }

    @Test
    void anonymousRequestToProtectedEndpointIsDeniedWith401() throws Exception {
        mockMvc.perform(get("/api/pets"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists("X-Request-Id"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message", containsString("Authentication required")));
    }

    @Test
    void staffReaderWithValidCsrfCannotMutateAndReceives403RoleDenial() throws Exception {
        MockHttpSession session = loginAs(READER_USER, READER_PASS);
        String csrf = fetchCsrf(session);
        long countBefore = petRepository.count();

        mockMvc.perform(post("/api/pets")
                        .session(session)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "microchipNumber": "MC-F4-DENIED", "name": "Denied", "species": "Cat" }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message", containsString("Insufficient role permissions")));

        assertThat(petRepository.count()).isEqualTo(countBefore);
    }

    @Test
    void clinicManagerWithValidCsrfCanCreateUpdateAndDeleteSuccessfully() throws Exception {
        MockHttpSession session = loginAs(MANAGER_USER, MANAGER_PASS);
        String csrf = fetchCsrf(session);

        MvcResult created = mockMvc.perform(post("/api/pets")
                        .session(session)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "microchipNumber": "MC-F4-OK-01", "name": "Poppy", "species": "Dog", "breed": "Poodle", "age": 2, "ownerId": 1 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(1))
                .andReturn();

        Long petId = extractId(created.getResponse().getContentAsString());

        mockMvc.perform(patch("/api/pets/" + petId)
                        .session(session)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "age": 3 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").value(3))
                .andExpect(jsonPath("$.name").value("Poppy"));

        mockMvc.perform(delete("/api/pets/" + petId)
                        .session(session)
                        .header("X-CSRF-TOKEN", csrf))
                .andExpect(status().isNoContent());
    }

    @Test
    void clinicManagerSubmittingInvalidPayloadReceives400WithFieldErrors() throws Exception {
        MockHttpSession session = loginAs(MANAGER_USER, MANAGER_PASS);
        String csrf = fetchCsrf(session);

        mockMvc.perform(post("/api/pets")
                        .session(session)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "microchipNumber": "", "name": "A", "species": "", "age": -5, "ownerEmail": "bad" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(greaterThanOrEqualTo(4)));
    }

    @Test
    void clinicManagerReceives404ForMissingResource409ForConflictAnd400ForInvalidSort() throws Exception {
        MockHttpSession session = loginAs(MANAGER_USER, MANAGER_PASS);
        String csrf = fetchCsrf(session);

        mockMvc.perform(get("/api/pets/99999").session(session))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(delete("/api/owners/1").session(session).header("X-CSRF-TOKEN", csrf))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // Regression test for Defect #1: unknown sort field returns 400 instead of 500
        mockMvc.perform(get("/api/pets").param("sort", "nonExistentField").session(session))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("Unsupported sort field")));
    }

    @Test
    void apiResponsesCarryCorrelationIdWithoutLeakingInternalStackTraces() throws Exception {
        MockHttpSession session = loginAs(MANAGER_USER, MANAGER_PASS);

        MvcResult res = mockMvc.perform(get("/api/pets/99999")
                        .session(session)
                        .header("X-Request-Id", "req-f4-verify-001"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("X-Request-Id", "req-f4-verify-001"))
                .andReturn();

        String body = res.getResponse().getContentAsString();
        assertThat(body).doesNotContain("java.lang.");
        assertThat(body).doesNotContain("Exception");
    }

    private MockHttpSession loginAs(String username, String password) throws Exception {
        MockHttpSession session = new MockHttpSession();
        String csrf = fetchCsrf(session);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private String fetchCsrf(MockHttpSession session) throws Exception {
        MvcResult res = mockMvc.perform(get("/api/auth/csrf").session(session))
                .andExpect(status().isOk())
                .andReturn();
        String json = res.getResponse().getContentAsString();
        int start = json.indexOf("\"token\":\"") + 9;
        return json.substring(start, json.indexOf("\"", start));
    }

    private Long extractId(String json) {
        int idx = json.indexOf("\"id\":") + 5;
        int end = idx;
        while (end < json.length() && Character.isDigit(json.charAt(end))) end++;
        return Long.parseLong(json.substring(idx, end));
    }
}
