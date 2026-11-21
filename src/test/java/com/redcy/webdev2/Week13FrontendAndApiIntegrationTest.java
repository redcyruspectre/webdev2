package com.redcy.webdev2;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "reader-test", roles = "STAFF_READER")
class Week13FrontendAndApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void staticFrontendIsServedAtRootOverHttp() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));

        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Veterinary Clinic Registry")))
                .andExpect(content().string(containsString("js/app.js")));
    }

    @Test
    void petsListReturnsPagedDtoWithOwnerFieldsAndNoEntityLeak() throws Exception {
        mockMvc.perform(get("/api/pets")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sort", "id")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(greaterThanOrEqualTo(5)))
                .andExpect(jsonPath("$.content[0].ownerId").isNumber())
                .andExpect(jsonPath("$.content[0].ownerName").isString())
                .andExpect(jsonPath("$.content[0].owner").doesNotExist())
                .andExpect(jsonPath("$.content[0].appointments").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(5)));
    }

    @Test
    void unmatchedSpeciesFilterReturns200WithEmptyContentArray() throws Exception {
        mockMvc.perform(get("/api/pets")
                        .param("page", "0")
                        .param("size", "5")
                        .param("species", "Reptile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void ownersListAndDetailReturnDtosAnd404WhenMissing() throws Exception {
        mockMvc.perform(get("/api/owners"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$[0].fullName").isString())
                .andExpect(jsonPath("$[0].petCount").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$[0].pets").doesNotExist());

        mockMvc.perform(get("/api/owners/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").isString());

        mockMvc.perform(get("/api/owners/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Owner not found with id: 99999"));
    }

    @Test
    void corsAllowsConfiguredLocalDevOriginAndRejectsUntrustedOrigin() throws Exception {
        mockMvc.perform(options("/api/pets")
                        .header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));

        mockMvc.perform(options("/api/pets")
                        .header("Origin", "http://untrusted.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
