package com.pragma.powerup.infrastructure.input.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SmsControllerDebugTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
        // Just check that the context loads
    }

    @Test
    void smsEndpointShouldExist() throws Exception {
        // Test that the endpoint is mapped - should return 405 (Method Not Allowed) or
        // 403 (Forbidden)
        mockMvc.perform(get("/api/v1/sms"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    if (status != 405 && status != 403) {
                        throw new AssertionError("Expected 405 or 403, got " + status);
                    }
                });
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void smsPostShouldWork() throws Exception {
        // Test basic POST request
        mockMvc.perform(post("/api/v1/sms")
                .with(csrf())
                .contentType("application/json")
                .content("{\"phone\":\"+573001234567\",\"message\":\"Test\"}"))
                .andExpect(status().isOk());
    }
}
