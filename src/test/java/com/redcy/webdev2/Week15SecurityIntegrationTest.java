package com.redcy.webdev2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import com.redcy.webdev2.repository.AppointmentRepository;
import com.redcy.webdev2.repository.ClinicAccountRepository;
import com.redcy.webdev2.repository.OwnerRepository;
import com.redcy.webdev2.repository.PetRepository;

/**
 * End-to-end Spring Security integration tests covering all 8 required Week 15 (F3) scenarios
 * using REAL BCrypt-hashed ClinicAccount records, REAL HttpSession state, and REAL /api/auth/csrf tokens.
 */
@SpringBootTest
@AutoConfigureMockMvc
class Week15SecurityIntegrationTest {

    private static final String MANAGER_USER = "f3_manager";
    private static final String MANAGER_PASS = "TestMgr#2026!";
    private static final String READER_USER = "f3_reader";
    private static final String READER_PASS = "TestRdr#2026!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClinicAccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @BeforeEach
    void provisionTestAccounts() {
        upsertAccount(MANAGER_USER, MANAGER_PASS, "Dr. Elena Cruz", "CLINIC_MANAGER");
        upsertAccount(READER_USER, READER_PASS, "Marco Reyes", "STAFF_READER");
    }

    private void upsertAccount(String username, String rawPassword, String fullName, String role) {
        ClinicAccount acct = accountRepository.findByUsernameIgnoreCase(username)
                .orElseGet(() -> new ClinicAccount(username, "", fullName, role));
        acct.setPasswordHash(passwordEncoder.encode(rawPassword));
        acct.setFullName(fullName);
        acct.setRole(role);
        acct.setEnabled(true);
        accountRepository.save(acct);
    }

    @Test
    void scenario1_anonymousProtectedRequestsReturn401Json() throws Exception {
        mockMvc.perform(get("/api/pets"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message", containsString("Authentication required")));

        mockMvc.perform(get("/api/owners"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void scenario2_and_3_bcryptHashedStorageValidLoginSucceedsAndInvalidPasswordDenied() throws Exception {
        // Verify password stored as BCrypt hash (not plaintext)
        ClinicAccount stored = accountRepository.findByUsernameIgnoreCase(MANAGER_USER).orElseThrow();
        assertThat(stored.getPasswordHash()).startsWith("$2");
        assertThat(stored.getPasswordHash()).isNotEqualTo(MANAGER_PASS);
        assertThat(passwordEncoder.matches(MANAGER_PASS, stored.getPasswordHash())).isTrue();

        // Scenario 3: Invalid password -> 401
        MockHttpSession badSession = new MockHttpSession();
        String badCsrf = fetchCsrfToken(badSession);
        mockMvc.perform(post("/api/auth/login")
                        .session(badSession)
                        .header("X-CSRF-TOKEN", badCsrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "username": "f3_manager", "password": "WrongPassword99!" }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message", containsString("Invalid username or password")));

        // Scenario 2: Valid login -> 200 + safe profile (no passwordHash leaked)
        MockHttpSession session = loginAs(MANAGER_USER, MANAGER_PASS);
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(MANAGER_USER))
                .andExpect(jsonPath("$.role").value("CLINIC_MANAGER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void scenario4_and_5_readerCanReadButCannotMutateEvenWithValidCsrfAndRowsStayUnchanged() throws Exception {
        MockHttpSession readerSession = loginAs(READER_USER, READER_PASS);
        String validCsrf = fetchCsrfToken(readerSession);

        // Scenario 4: Permitted read endpoints return 200
        mockMvc.perform(get("/api/pets").session(readerSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
        mockMvc.perform(get("/api/owners").session(readerSession))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/veterinarians").session(readerSession))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/appointments").session(readerSession))
                .andExpect(status().isOk());

        // Record DB counts before unauthorized mutation attempts
        long petsBefore = petRepository.count();
        long ownersBefore = ownerRepository.count();
        long apptsBefore = appointmentRepository.count();

        // Scenario 5: Read-only role WITH valid session + valid CSRF token -> 403 role denial (NOT CSRF denial!)
        mockMvc.perform(post("/api/pets")
                        .session(readerSession)
                        .header("X-CSRF-TOKEN", validCsrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "microchipNumber": "MC-BLOCKED-1", "name": "BlockedPet", "species": "Dog" }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message", containsString("Insufficient role permissions")));

        mockMvc.perform(delete("/api/owners/1")
                        .session(readerSession)
                        .header("X-CSRF-TOKEN", validCsrf))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("Insufficient role permissions")));

        mockMvc.perform(post("/api/appointments/book")
                        .session(readerSession)
                        .header("X-CSRF-TOKEN", validCsrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "petId": 1, "veterinarianId": 1, "appointmentDate": "2026-11-28T11:00:00", "reason": "Blocked booking" }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("Insufficient role permissions")));

        // Verify zero database mutations occurred
        assertThat(petRepository.count()).isEqualTo(petsBefore);
        assertThat(ownerRepository.count()).isEqualTo(ownersBefore);
        assertThat(appointmentRepository.count()).isEqualTo(apptsBefore);
    }

    @Test
    void scenario6_7_and_8_managerMutatesWithCsrfRejectedWithoutCsrfAndLogoutInvalidatesSession() throws Exception {
        MockHttpSession managerSession = loginAs(MANAGER_USER, MANAGER_PASS);
        long petsBefore = petRepository.count();

        // Scenario 7a: Missing CSRF token -> 403 CSRF error, DB unchanged
        mockMvc.perform(post("/api/pets")
                        .session(managerSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "microchipNumber": "MC-NO-CSRF", "name": "NoCsrfPet", "species": "Cat" }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message", containsString("CSRF token missing or invalid")));

        // Scenario 7b: Invalid CSRF token -> 403 CSRF error, DB unchanged
        mockMvc.perform(post("/api/pets")
                        .session(managerSession)
                        .header("X-CSRF-TOKEN", "invalid-token-value")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "microchipNumber": "MC-BAD-CSRF", "name": "BadCsrfPet", "species": "Cat" }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("CSRF token missing or invalid")));

        assertThat(petRepository.count()).isEqualTo(petsBefore);

        // Scenario 6: Authorized manager WITH valid CSRF token -> 201 Create, 200 Update, 204 Delete
        String validCsrf = fetchCsrfToken(managerSession);
        MvcResult created = mockMvc.perform(post("/api/pets")
                        .session(managerSession)
                        .header("X-CSRF-TOKEN", validCsrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "microchipNumber": "MC-F3-MGR-1", "name": "SecPet", "species": "Dog", "breed": "Beagle", "age": 3, "ownerId": 1 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("SecPet"))
                .andReturn();

        Long petId = extractLongId(created.getResponse().getContentAsString());
        assertThat(petRepository.count()).isEqualTo(petsBefore + 1);

        mockMvc.perform(put("/api/pets/" + petId)
                        .session(managerSession)
                        .header("X-CSRF-TOKEN", validCsrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "microchipNumber": "MC-F3-MGR-1", "name": "SecPet Updated", "species": "Dog", "breed": "Beagle", "age": 4, "ownerId": 1 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("SecPet Updated"));

        mockMvc.perform(delete("/api/pets/" + petId)
                        .session(managerSession)
                        .header("X-CSRF-TOKEN", validCsrf))
                .andExpect(status().isNoContent());
        assertThat(petRepository.count()).isEqualTo(petsBefore);

        // Scenario 8: Logout invalidates session -> subsequent protected requests return 401
        mockMvc.perform(post("/api/auth/logout")
                        .session(managerSession)
                        .header("X-CSRF-TOKEN", validCsrf))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("Signed out")));

        mockMvc.perform(get("/api/pets").session(managerSession))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/auth/me").session(managerSession))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    private MockHttpSession loginAs(String username, String password) throws Exception {
        MockHttpSession session = new MockHttpSession();
        String csrf = fetchCsrfToken(session);
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andReturn();
        return (MockHttpSession) loginResult.getRequest().getSession(false);
    }

    private String fetchCsrfToken(MockHttpSession session) throws Exception {
        MvcResult res = mockMvc.perform(get("/api/auth/csrf").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andReturn();
        String json = res.getResponse().getContentAsString();
        String marker = "\"token\":\"";
        int start = json.indexOf(marker) + marker.length();
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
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
