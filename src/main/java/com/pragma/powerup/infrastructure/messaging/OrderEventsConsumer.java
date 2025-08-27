package com.pragma.powerup.infrastructure.messaging;

import com.pragma.powerup.application.dto.OrderStatusChangedEventDto;
import com.pragma.powerup.domain.usecase.ProcessOrderReadyEventUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventsConsumer {

    private final ProcessOrderReadyEventUseCase processOrderReadyEventUseCase;

    @RabbitListener(queues = RabbitMQConfig.MSG_STATUS_CHANGED_QUEUE)
    public void onOrderStatusChanged(OrderStatusChangedEventDto event) {
        if ("LISTO".equalsIgnoreCase(event.getNewStatus())) {
            processOrderReadyEventUseCase.process(
                    event.getEventId(), event.getOrderId(), event.getCustomerId(), event.getPin());
        }
    }
}
