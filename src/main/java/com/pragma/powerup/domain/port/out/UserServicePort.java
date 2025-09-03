package com.pragma.powerup.domain.port.out;

import com.pragma.powerup.domain.model.User;

/**
 * Puerto de salida para obtener información de usuarios
 * Define el contrato para comunicación con usuarios-service
 */
public interface UserServicePort {

    /**
     * Obtiene información del usuario por ID
     *
     * @param userId ID del usuario
     * @return Información del usuario
     * @throws RuntimeException si el usuario no existe
     */
    User getUserById(Long userId);
}
