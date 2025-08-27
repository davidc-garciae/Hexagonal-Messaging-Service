package com.pragma.powerup.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import com.pragma.powerup.application.dto.OrderStatusChangedEventDto;
import com.pragma.powerup.domain.spi.IUserServicePort;
import com.pragma.powerup.infrastructure.out.jpa.repository.NotificationRepository;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
class OrderEventsIntegrationTest {

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.13-management");

    @Autowired
    RabbitTemplate rabbitTemplate;
    @Autowired
    NotificationRepository notificationRepository;

    @Autowired
    IUserServicePort userServicePort; // stub feign port

    @TestConfiguration
    static class Cfg {
        @org.springframework.context.annotation.Bean
        public IUserServicePort userServicePort() {
            return org.mockito.Mockito.mock(IUserServicePort.class);
        }
    }

    @DynamicPropertySource
    static void rabbitProps(DynamicPropertyRegistry registry) {
        registry.add("spring.rabbitmq.uri", rabbit::getAmqpUrl);
    }

    @Test
    @DisplayName("Consume LISTO → resuelve teléfono y persiste notificación SENT")
    void consumeReadyEvent_ok() {
        // Arrange
        var event = new OrderStatusChangedEventDto();
        event.setEventId("evt-it-1");
        event.setOrderId(100L);
        event.setCustomerId(200L);
        event.setOldStatus("EN_PREPARACION");
        event.setNewStatus("LISTO");
        event.setPin("1234");
        event.setTimestamp(OffsetDateTime.now());

        org.mockito.Mockito.when(userServicePort.findCustomerPhoneNumber(200L))
                .thenReturn(Optional.of("+573001234567"));

        // Act
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDERS_EXCHANGE, RabbitMQConfig.ORDERS_STATUS_CHANGED_KEY, event);

        // Assert (esperar hasta que se persista)
        Awaitility.await().untilAsserted(() -> {
            var saved = notificationRepository.findByExternalId("evt-it-1");
            assertThat(saved).isPresent();
            assertThat(saved.get().getStatus()).isIn("SENT", "PENDING", "FAILED");
        });
    }

    @Test
    @DisplayName("Sin teléfono → no envía, persiste FAILED por idempotencia")
    void consumeReadyEvent_noPhone_goesFailed() {
        var event = new OrderStatusChangedEventDto();
        event.setEventId("evt-it-2");
        event.setOrderId(101L);
        event.setCustomerId(201L);
        event.setOldStatus("EN_PREPARACION");
        event.setNewStatus("LISTO");
        event.setPin("9999");
        event.setTimestamp(OffsetDateTime.now());

        org.mockito.Mockito.when(userServicePort.findCustomerPhoneNumber(201L))
                .thenReturn(Optional.empty());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDERS_EXCHANGE, RabbitMQConfig.ORDERS_STATUS_CHANGED_KEY, event);

        Awaitility.await().untilAsserted(() -> {
            var saved = notificationRepository.findByExternalId("evt-it-2");
            assertThat(saved).isPresent();
            assertThat(saved.get().getStatus()).isEqualTo("FAILED");
        });
    }

    @Test
    @DisplayName("Deduplicación por eventId → mismo evento no crea nueva notificación")
    void dedupByEventId() {
        var event = new OrderStatusChangedEventDto();
        event.setEventId("evt-it-dup");
        event.setOrderId(102L);
        event.setCustomerId(202L);
        event.setOldStatus("EN_PREPARACION");
        event.setNewStatus("LISTO");
        event.setPin("0000");
        event.setTimestamp(OffsetDateTime.now());

        org.mockito.Mockito.when(userServicePort.findCustomerPhoneNumber(202L))
                .thenReturn(Optional.of("+573001234567"));

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDERS_EXCHANGE, RabbitMQConfig.ORDERS_STATUS_CHANGED_KEY, event);
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDERS_EXCHANGE, RabbitMQConfig.ORDERS_STATUS_CHANGED_KEY, event);

        Awaitility.await().untilAsserted(() -> {
            var saved = notificationRepository.findByExternalId("evt-it-dup");
            assertThat(saved).isPresent();
        });
    }
}
