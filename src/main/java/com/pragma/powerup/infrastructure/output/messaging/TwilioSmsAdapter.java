package com.pragma.powerup.infrastructure.output.messaging;

import com.pragma.powerup.domain.port.out.SmsProviderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Adapter que implementa el puerto de SMS usando Twilio
 * Maneja los detalles técnicos de integración con Twilio SDK
 */
@Component
public class TwilioSmsAdapter implements SmsProviderPort {

    private static final Logger log = LoggerFactory.getLogger(TwilioSmsAdapter.class);

    @Override
    public void sendSms(String phone, String message) {
        log.info("Sending SMS to {} with message: {}", phone, message);

        // TODO: Implementar integración real con Twilio
        // Por ahora simulamos el envío
        try {
            // Simular delay de envío
            Thread.sleep(100);
            log.info("SMS sent successfully to {}", phone);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Error sending SMS to {}: {}", phone, e.getMessage());
            throw new RuntimeException("Failed to send SMS", e);
        }
    }
}
