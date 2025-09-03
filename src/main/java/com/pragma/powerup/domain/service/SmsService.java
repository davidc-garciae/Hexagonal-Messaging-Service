package com.pragma.powerup.domain.service;

import com.pragma.powerup.domain.model.User;
import com.pragma.powerup.domain.port.in.SendSmsUseCase;
import com.pragma.powerup.domain.port.out.SmsProviderPort;
import com.pragma.powerup.domain.port.out.UserServicePort;

/**
 * Servicio de dominio que implementa la lógica de negocio para envío de SMS
 * Implementa los casos de uso definidos en los puertos de entrada
 */
public class SmsService implements SendSmsUseCase {

    private final SmsProviderPort smsProviderPort;
    private final UserServicePort userServicePort;

    public SmsService(SmsProviderPort smsProviderPort, UserServicePort userServicePort) {
        this.smsProviderPort = smsProviderPort;
        this.userServicePort = userServicePort;
    }

    @Override
    public void sendSms(String phone, String message) {
        // Validaciones de dominio
        validatePhone(phone);
        validateMessage(message);

        // Delegar al puerto de salida
        smsProviderPort.sendSms(phone, message);
    }

    @Override
    public void notifyOrderReady(Long userId, Long orderId, String pin) {
        // Obtener información del usuario
        User user = userServicePort.getUserById(userId);

        // Construir mensaje de pedido listo
        String message = buildOrderReadyMessage(orderId, pin);

        // Enviar SMS
        sendSms(user.getPhone(), message);
    }

    private void validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be null or empty");
        }
        if (!phone.matches("^\\+?[1-9]\\d{1,14}$")) {
            throw new IllegalArgumentException("Invalid phone number format");
        }
    }

    private void validateMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Message cannot be null or empty");
        }
        if (message.length() > 160) {
            throw new IllegalArgumentException("Message cannot exceed 160 characters");
        }
    }

    private String buildOrderReadyMessage(Long orderId, String pin) {
        return String.format("Your order #%d is ready for pickup! Security PIN: %s", orderId, pin);
    }
}
