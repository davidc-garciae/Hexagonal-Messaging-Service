package com.pragma.powerup.domain.port.out;

/**
 * Puerto de salida para proveedores de SMS
 * Define el contrato para envío de mensajes SMS
 */
public interface SmsProviderPort {

    /**
     * Envía un SMS al número especificado
     *
     * @param phone   Número de teléfono destinatario
     * @param message Contenido del mensaje
     * @throws RuntimeException si hay error en el envío
     */
    void sendSms(String phone, String message);
}
