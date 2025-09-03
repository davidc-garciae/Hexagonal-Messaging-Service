package com.pragma.powerup.domain.service;

import com.pragma.powerup.domain.model.User;
import com.pragma.powerup.domain.port.out.SmsProviderPort;
import com.pragma.powerup.domain.port.out.UserServicePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para SmsService (Dominio)
 * Valida la lógica de negocio pura sin dependencias externas
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SmsService - Tests de Dominio")
class SmsServiceTest {

    @Mock
    private SmsProviderPort smsProviderPort;

    @Mock
    private UserServicePort userServicePort;

    private SmsService smsService;

    @BeforeEach
    void setUp() {
        smsService = new SmsService(smsProviderPort, userServicePort);
    }

    @Test
    @DisplayName("✅ Envío exitoso de SMS con datos válidos")
    void sendSms_ValidData_Success() {
        // Given
        String phone = "+573001234567";
        String message = "Your order is ready!";

        // When
        smsService.sendSms(phone, message);

        // Then
        verify(smsProviderPort, times(1)).sendSms(phone, message);
    }

    @Test
    @DisplayName("❌ Falla con teléfono nulo")
    void sendSms_NullPhone_ThrowsException() {
        // Given
        String phone = null;
        String message = "Your order is ready!";

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> smsService.sendSms(phone, message));

        assertEquals("Phone number cannot be null or empty", exception.getMessage());
        verify(smsProviderPort, never()).sendSms(anyString(), anyString());
    }

    @Test
    @DisplayName("❌ Falla con teléfono vacío")
    void sendSms_EmptyPhone_ThrowsException() {
        // Given
        String phone = "   ";
        String message = "Your order is ready!";

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> smsService.sendSms(phone, message));

        assertEquals("Phone number cannot be null or empty", exception.getMessage());
        verify(smsProviderPort, never()).sendSms(anyString(), anyString());
    }

    @Test
    @DisplayName("❌ Falla con formato de teléfono inválido")
    void sendSms_InvalidPhoneFormat_ThrowsException() {
        // Given
        String phone = "invalid-phone";
        String message = "Your order is ready!";

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> smsService.sendSms(phone, message));

        assertEquals("Invalid phone number format", exception.getMessage());
        verify(smsProviderPort, never()).sendSms(anyString(), anyString());
    }

    @Test
    @DisplayName("❌ Falla con mensaje nulo")
    void sendSms_NullMessage_ThrowsException() {
        // Given
        String phone = "+573001234567";
        String message = null;

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> smsService.sendSms(phone, message));

        assertEquals("Message cannot be null or empty", exception.getMessage());
        verify(smsProviderPort, never()).sendSms(anyString(), anyString());
    }

    @Test
    @DisplayName("❌ Falla con mensaje muy largo")
    void sendSms_MessageTooLong_ThrowsException() {
        // Given
        String phone = "+573001234567";
        String message = "A".repeat(161); // 161 caracteres

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> smsService.sendSms(phone, message));

        assertEquals("Message cannot exceed 160 characters", exception.getMessage());
        verify(smsProviderPort, never()).sendSms(anyString(), anyString());
    }

    @Test
    @DisplayName("✅ Notifica pedido listo correctamente")
    void notifyOrderReady_ValidData_Success() {
        // Given
        Long userId = 123L;
        Long orderId = 456L;
        String pin = "789012";

        User user = new User(userId, "John Doe", "john@example.com", "+573001234567");
        when(userServicePort.getUserById(userId)).thenReturn(user);

        // When
        smsService.notifyOrderReady(userId, orderId, pin);

        // Then
        verify(userServicePort, times(1)).getUserById(userId);
        verify(smsProviderPort, times(1)).sendSms(
                "+573001234567",
                "Your order #456 is ready for pickup! Security PIN: 789012");
    }

    @Test
    @DisplayName("✅ Acepta teléfonos con formato internacional")
    void sendSms_InternationalPhone_Success() {
        // Given
        String phone = "+1234567890123";
        String message = "Test message";

        // When
        smsService.sendSms(phone, message);

        // Then
        verify(smsProviderPort, times(1)).sendSms(phone, message);
    }

    @Test
    @DisplayName("✅ Acepta teléfonos sin símbolo +")
    void sendSms_PhoneWithoutPlus_Success() {
        // Given
        String phone = "573001234567";
        String message = "Test message";

        // When
        smsService.sendSms(phone, message);

        // Then
        verify(smsProviderPort, times(1)).sendSms(phone, message);
    }
}
