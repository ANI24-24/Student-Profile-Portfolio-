package com.portfolio.userservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs against H2 (profile "h2") so the tests do not need MySQL. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class UserServiceApiTest {

    private static final String WEB_KEY = "spp_web_8f3c91d2a7b64e05";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requestWithoutApiKeyIsRejected() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerNeverReturnsPassword() throws Exception {
        mockMvc.perform(post("/api/users").header("X-API-KEY", WEB_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Nila\",\"email\":\"nila@example.com\",\"password\":\"Secret123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("nila@example.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void duplicateEmailIsConflict() throws Exception {
        mockMvc.perform(post("/api/users").header("X-API-KEY", WEB_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Copy\",\"email\":\"priya@example.com\",\"password\":\"Secret123\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void loginWithCorrectPassword() throws Exception {
        mockMvc.perform(post("/api/users/login").header("X-API-KEY", WEB_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"priya@example.com\",\"password\":\"DemoPass456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Priya Sharma"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void adminAccountLogsInWithAdminRole() throws Exception {
        mockMvc.perform(post("/api/users/login").header("X-API-KEY", WEB_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@portline.dev\",\"password\":\"Admin@2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void fiveWrongPasswordsLockTheAccount() throws Exception {
        mockMvc.perform(post("/api/users").header("X-API-KEY", WEB_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lock Test\",\"email\":\"lock@example.com\",\"password\":\"RightPass1\"}"))
                .andExpect(status().isCreated());

        String wrong = "{\"email\":\"lock@example.com\",\"password\":\"WrongPass\"}";
        for (int i = 0; i < 4; i++) {
            mockMvc.perform(post("/api/users/login").header("X-API-KEY", WEB_KEY)
                            .contentType(MediaType.APPLICATION_JSON).content(wrong))
                    .andExpect(status().isUnauthorized());
        }
        mockMvc.perform(post("/api/users/login").header("X-API-KEY", WEB_KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(wrong))
                .andExpect(status().isLocked());

        // even the right password is refused while locked
        mockMvc.perform(post("/api/users/login").header("X-API-KEY", WEB_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"lock@example.com\",\"password\":\"RightPass1\"}"))
                .andExpect(status().isLocked());
    }
}
