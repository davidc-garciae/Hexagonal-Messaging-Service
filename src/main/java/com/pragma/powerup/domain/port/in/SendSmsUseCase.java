package com.pragma.powerup.domain.port.in;

/**
 * Puerto de entrada para el caso de uso de envío de SMS
 * Define el contrato para notificar que un pedido está listo
 */
public interface SendSmsUseCase {

    /**
     * Envía SMS de notificación de pedido listo
     *
     * @param phone   Número de teléfono del cliente
     * @param message Mensaje a enviar
     */
    void sendSms(String phone, String message);

    /**
     * Notifica que un pedido está listo (HU-014)
     *
     * @param userId  ID del cliente
     * @param orderId ID del pedido
     * @param pin     PIN de seguridad generado
     */
    void notifyOrderReady(Long userId, Long orderId, String pin);
}
