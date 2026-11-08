package com.portfolio.studentservice;

import com.portfolio.studentservice.client.ProjectServiceClient;
import com.portfolio.studentservice.dto.ProjectView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentServiceApiTest {

    private static final String WEB_KEY = "spp_web_8f3c91d2a7b64e05";

    @Autowired
    private MockMvc mockMvc;

    // The Project Service is replaced by a mock, so these tests run without port 8083
    @MockitoBean
    private ProjectServiceClient projectServiceClient;

    @Test
    void healthIsPublicAndNamesThisServer() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Served-By", "student-service:8081"))
                .andExpect(jsonPath("$.port").value(8081))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void requestWithoutApiKeyIsRejected() throws Exception {
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", containsString("Missing API key")));
    }

    @Test
    void requestWithWrongApiKeyIsRejected() throws Exception {
        mockMvc.perform(get("/api/students").header("X-API-KEY", "not-a-real-key"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid API key."));
    }

    @Test
    void listsStudentsWithValidKey() throws Exception {
        mockMvc.perform(get("/api/students").header("X-API-KEY", WEB_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("G. Anirudh"));
    }

    @Test
    void cgpaAboveTenBreaksBusinessRule() throws Exception {
        String body = """
                {"name":"Test Student","email":"test.cgpa@example.com","department":"CSE",
                 "yearOfStudy":2,"cgpa":11.5,"bio":"","skills":["Java"]}
                """;
        mockMvc.perform(post("/api/students").header("X-API-KEY", WEB_KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("CGPA")));
    }

    @Test
    void portfolioCombinesProjectsFromProjectService() throws Exception {
        when(projectServiceClient.findProjectsForStudent(1L)).thenReturn(Optional.of(List.of(
                new ProjectView(1L, 1L, "Demo", "", "Java", "", "COMPLETED", true))));

        mockMvc.perform(get("/api/students/1/portfolio").header("X-API-KEY", WEB_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectServiceAvailable").value(true))
                .andExpect(jsonPath("$.academicStanding").value("Distinction"))
                .andExpect(jsonPath("$.profileCompleteness").value(100));
    }

    @Test
    void portfolioStillLoadsWhenProjectServiceIsDown() throws Exception {
        when(projectServiceClient.findProjectsForStudent(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/students/1/portfolio").header("X-API-KEY", WEB_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectServiceAvailable").value(false))
                .andExpect(jsonPath("$.totalProjects").value(0))
                .andExpect(jsonPath("$.profileCompleteness").value(50));
    }
}
