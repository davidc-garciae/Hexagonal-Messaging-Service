package com.pragma.powerup.infrastructure.output.messaging;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para TwilioSmsAdapter
 * Valida el comportamiento del adapter de SMS
 */
@DisplayName("TwilioSmsAdapter - Tests Unitarios")
class TwilioSmsAdapterTest {

    private TwilioSmsAdapter twilioSmsAdapter;

    @BeforeEach
    void setUp() {
        twilioSmsAdapter = new TwilioSmsAdapter();
    }

    @Test
    @DisplayName("✅ Envía SMS exitosamente")
    void sendSms_ValidData_Success() {
        // Given
        String phone = "+573001234567";
        String message = "Test message";

        // When & Then - No debe lanzar excepción
        assertDoesNotThrow(() -> twilioSmsAdapter.sendSms(phone, message));
    }

    @Test
    @DisplayName("✅ Maneja correctamente números internacionales")
    void sendSms_InternationalNumber_Success() {
        // Given
        String phone = "+1234567890";
        String message = "International test";

        // When & Then - No debe lanzar excepción
        assertDoesNotThrow(() -> twilioSmsAdapter.sendSms(phone, message));
    }

    @Test
    @DisplayName("✅ Maneja mensajes largos")
    void sendSms_LongMessage_Success() {
        // Given
        String phone = "+573001234567";
        String message = "This is a longer message that might be used for order notifications with detailed information";

        // When & Then - No debe lanzar excepción
        assertDoesNotThrow(() -> twilioSmsAdapter.sendSms(phone, message));
    }
}
