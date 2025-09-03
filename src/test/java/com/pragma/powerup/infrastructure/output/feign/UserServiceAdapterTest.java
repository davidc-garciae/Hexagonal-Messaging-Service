package com.pragma.powerup.infrastructure.output.feign;

import com.pragma.powerup.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para UserServiceAdapter
 * Valida el comportamiento del adapter de usuarios
 */
@DisplayName("UserServiceAdapter - Tests Unitarios")
class UserServiceAdapterTest {

    private UserServiceAdapter userServiceAdapter;

    @BeforeEach
    void setUp() {
        userServiceAdapter = new UserServiceAdapter();
    }

    @Test
    @DisplayName("✅ Obtiene usuario exitosamente")
    void getUserById_ValidId_ReturnsUser() {
        // Given
        Long userId = 123L;

        // When
        User result = userServiceAdapter.getUserById(userId);

        // Then
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertNotNull(result.getName());
        assertNotNull(result.getEmail());
        assertNotNull(result.getPhone());
        assertTrue(result.getPhone().startsWith("+"));
    }

    @Test
    @DisplayName("✅ Devuelve datos consistentes para el mismo ID")
    void getUserById_SameIdMultipleTimes_ReturnsConsistentData() {
        // Given
        Long userId = 456L;

        // When
        User user1 = userServiceAdapter.getUserById(userId);
        User user2 = userServiceAdapter.getUserById(userId);

        // Then
        assertEquals(user1.getId(), user2.getId());
        assertEquals(user1.getName(), user2.getName());
        assertEquals(user1.getEmail(), user2.getEmail());
        assertEquals(user1.getPhone(), user2.getPhone());
    }
}
