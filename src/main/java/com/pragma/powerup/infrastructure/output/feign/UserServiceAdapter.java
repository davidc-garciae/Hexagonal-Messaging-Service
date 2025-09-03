package com.pragma.powerup.infrastructure.output.feign;

import com.pragma.powerup.domain.model.User;
import com.pragma.powerup.domain.port.out.UserServicePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Adapter que implementa el puerto de usuarios usando Feign Client
 * Maneja la comunicación con usuarios-service
 */
@Component
public class UserServiceAdapter implements UserServicePort {

    private static final Logger log = LoggerFactory.getLogger(UserServiceAdapter.class);

    // TODO: Inyectar UserServiceClient cuando esté implementado

    @Override
    public User getUserById(Long userId) {
        log.info("Fetching user information for userId: {}", userId);

        // TODO: Implementar llamada real a usuarios-service via Feign
        // Por ahora simulamos la respuesta
        return new User(
                userId,
                "John Doe",
                "john.doe@example.com",
                "+573001234567");
    }
}
