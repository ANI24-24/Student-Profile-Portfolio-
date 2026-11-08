package com.portfolio.messageservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MessageServiceApiTest {

    private static final String WEB_KEY = "spp_web_8f3c91d2a7b64e05";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requestWithoutApiKeyIsRejected() throws Exception {
        mockMvc.perform(get("/api/messages").param("studentId", "1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void inboxHasSampleMessages() throws Exception {
        mockMvc.perform(get("/api/messages/stats").param("studentId", "1").header("X-API-KEY", WEB_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unread").isNumber());
    }

    @Test
    void fourthMessageInTenMinutesIsRefused() throws Exception {
        String body = """
                {"studentId":1,"senderName":"Ravi","senderEmail":"ravi.spam@example.com",
                 "subject":"Hi","body":"Hello there"}
                """;
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/messages").header("X-API-KEY", WEB_KEY)
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.read").value(false));
        }
        mockMvc.perform(post("/api/messages").header("X-API-KEY", WEB_KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void invalidEmailIsRejected() throws Exception {
        mockMvc.perform(post("/api/messages").header("X-API-KEY", WEB_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"senderName\":\"A\",\"senderEmail\":\"not-an-email\",\"body\":\"x\"}"))
                .andExpect(status().isBadRequest());
    }
}
