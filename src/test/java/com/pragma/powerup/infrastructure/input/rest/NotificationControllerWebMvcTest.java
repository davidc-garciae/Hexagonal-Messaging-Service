package com.pragma.powerup.infrastructure.input.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.powerup.application.dto.NotificationResponseDto;
import com.pragma.powerup.application.dto.SMSRequestDto;
import com.pragma.powerup.application.handler.NotificationHandler;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(NotificationController.class)
@AutoConfigureMockMvc(addFilters = false)
class NotificationControllerWebMvcTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private NotificationHandler notificationHandler;

  @TestConfiguration
  static class TestConfig {
    @Bean
    NotificationHandler notificationHandler() {
      return Mockito.mock(NotificationHandler.class);
    }
  }

  @Test
  @DisplayName("POST /api/v1/notifications/test-sms retorna 200")
  void sendTestSms_ok() throws Exception {
    SMSRequestDto req = new SMSRequestDto();
    req.setPhoneNumber("+573001112233");
    req.setMessage("hello");
    req.setType("TEST");

    NotificationResponseDto resp = new NotificationResponseDto();
    resp.setStatus("SENT");
    resp.setMessageId("sid");
    resp.setTimestamp(OffsetDateTime.now());
    Mockito.when(notificationHandler.sendTestSMS(Mockito.any())).thenReturn(resp);

    mockMvc
        .perform(
            post("/api/v1/notifications/test-sms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isOk());
  }
}
