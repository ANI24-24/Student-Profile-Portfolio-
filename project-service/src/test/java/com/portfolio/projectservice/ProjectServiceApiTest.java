package com.portfolio.projectservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProjectServiceApiTest {

    private static final String WEB_KEY = "spp_web_8f3c91d2a7b64e05";
    private static final String INTERNAL_KEY = "spp_int_41d7e9a0c3b25f68";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requestWithoutApiKeyIsRejected() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void returnsProjectsOfOneStudent() throws Exception {
        mockMvc.perform(get("/api/projects").param("studentId", "1").header("X-API-KEY", WEB_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].title").value("Student Portfolio Microservices"));
    }

    @Test
    void plannedProjectCannotBeFeatured() throws Exception {
        // project 4 = Library Management System (PLANNED)
        mockMvc.perform(put("/api/projects/4/feature").header("X-API-KEY", WEB_KEY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Only completed projects")));
    }

    @Test
    void sixthProjectBreaksPortfolioLimit() throws Exception {
        for (int i = 1; i <= 5; i++) {
            mockMvc.perform(post("/api/projects").header("X-API-KEY", WEB_KEY)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"studentId\":90,\"title\":\"Project " + i + "\",\"status\":\"PLANNED\"}"))
                    .andExpect(status().isCreated());
        }
        mockMvc.perform(post("/api/projects").header("X-API-KEY", WEB_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":90,\"title\":\"Project 6\",\"status\":\"PLANNED\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("at most 5")));
    }

    @Test
    void onlyInternalKeyCanBulkDelete() throws Exception {
        mockMvc.perform(delete("/api/projects").param("studentId", "3").header("X-API-KEY", WEB_KEY))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/projects").param("studentId", "3").header("X-API-KEY", INTERNAL_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.removed").value(1));
    }
}
