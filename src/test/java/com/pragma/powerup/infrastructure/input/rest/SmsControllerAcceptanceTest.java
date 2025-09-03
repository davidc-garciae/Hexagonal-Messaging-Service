package com.pragma.powerup.infrastructure.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.powerup.application.dto.request.SmsRequestDto;
import com.pragma.powerup.domain.port.in.SendSmsUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests de Criterios de Aceptación para HU-014: Notificar Pedido Listo
 *
 * Criterios a validar:
 * 1. SMS al teléfono del cliente
 * 2. Contenido SMS: Pedido listo + PIN de seguridad
 * 3. Autorización: Solo ADMIN/EMPLOYEE
 * 4. Endpoint principal: POST /api/v1/sms
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("HU-014: Notificar Pedido Listo - Criterios de Aceptación")
class SmsControllerAcceptanceTest {

    @MockBean
    private SendSmsUseCase sendSmsUseCase;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("✅ CA-1: ADMIN puede enviar SMS de pedido listo con datos colombianos")
    @WithMockUser(roles = "ADMIN")
    void admin_CanSendOrderReadySms_ColombianData() throws Exception {
        // Given - Usuario ADMIN
        SmsRequestDto request = new SmsRequestDto();
        request.setPhone("+573001234567");
        request.setMessage("Your order #123 is ready. PIN: 456789");

        // When - Enviar SMS con datos colombianos
        mockMvc.perform(post("/api/v1/sms")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // Then - Verificar que se llamó al caso de uso
        verify(sendSmsUseCase, times(1)).sendSms("+573001234567", "Your order #123 is ready. PIN: 456789");
    }
}
