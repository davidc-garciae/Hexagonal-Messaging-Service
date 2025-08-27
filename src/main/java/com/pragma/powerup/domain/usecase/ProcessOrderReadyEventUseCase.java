package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.spi.IUserServicePort;

public class ProcessOrderReadyEventUseCase {

    private final SendSMSUseCase sendSMSUseCase;
    private final IUserServicePort userServicePort;

    public ProcessOrderReadyEventUseCase(
            SendSMSUseCase sendSMSUseCase, IUserServicePort userServicePort) {
        this.sendSMSUseCase = sendSMSUseCase;
        this.userServicePort = userServicePort;
    }

    public void process(String eventId, Long orderId, Long customerId, String pin) {
        String externalId = eventId != null ? eventId : ("order:" + orderId + ":LISTO:" + pin);
        String message = String.format("Order #%d is ready. PIN: %s", orderId, pin);
        String phoneNumber = userServicePort
                .findCustomerPhoneNumber(customerId)
                .orElseThrow(() -> new IllegalStateException("Customer phone not found"));
        sendSMSUseCase.send(externalId, phoneNumber, message);
    }
}
