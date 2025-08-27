package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.model.Notification;
import com.pragma.powerup.domain.spi.INotificationPersistencePort;
import com.pragma.powerup.domain.spi.ISMSProviderPort;
import java.time.OffsetDateTime;

public class SendSMSUseCase {

  private final ISMSProviderPort smsProviderPort;
  private final INotificationPersistencePort notificationPersistencePort;

  public SendSMSUseCase(
      ISMSProviderPort smsProviderPort, INotificationPersistencePort notificationPersistencePort) {
    this.smsProviderPort = smsProviderPort;
    this.notificationPersistencePort = notificationPersistencePort;
  }

  public Notification send(String externalId, String phoneNumber, String message) {
    // Idempotencia
    var existing = notificationPersistencePort.findByExternalId(externalId);
    if (existing.isPresent()) {
      return existing.get();
    }

    Notification notification = new Notification();
    notification.setExternalId(externalId);
    notification.setPhoneNumber(phoneNumber);
    notification.setMessage(message);
    notification.setCreatedAt(OffsetDateTime.now());
    notification.setStatus("PENDING");

    try {
      String providerId = smsProviderPort.send(phoneNumber, message);
      notification.setProviderMessageId(providerId);
      notification.setStatus("SENT");
    } catch (Exception e) {
      notification.setStatus("FAILED");
    }

    return notificationPersistencePort.save(notification);
  }
}
