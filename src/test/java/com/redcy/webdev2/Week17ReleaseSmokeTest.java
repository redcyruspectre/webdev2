package com.redcy.webdev2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class Week17ReleaseSmokeTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointReportsUpAndDatabaseConnectivityWithoutLeakingInternals() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("UP"))
                .andExpect(jsonPath("$.timestamp").isString())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        assertThat(body).doesNotContain("jdbc:");
        assertThat(body).doesNotContain("password");
        assertThat(body).doesNotContain("H2");
        assertThat(body).doesNotContain("mysql");
    }

    @Test
    void packagedFrontendDefaultsToSameOriginForNonSplitDeployments() throws Exception {
        mockMvc.perform(get("/js/api.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("LOCAL_DEV_SPLIT_PORTS")))
                .andExpect(content().string(containsString("export const API_BASE = IS_LOCAL_SPLIT_DEV")));
    }
}
