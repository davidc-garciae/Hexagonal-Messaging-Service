package com.pragma.powerup.infrastructure.out.external;

import com.pragma.powerup.domain.spi.ISMSProviderPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "messaging.sms.enabled", havingValue = "false", matchIfMissing = true)
public class NoOpSmsProviderAdapter implements ISMSProviderPort {
    @Override
    public String send(String toPhoneNumber, String message) {
        // No real sending, return synthetic id
        return "noop-" + System.currentTimeMillis();
    }
}
