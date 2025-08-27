package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.Notification;
import java.util.Optional;

public interface INotificationPersistencePort {
  Notification save(Notification notification);

  Optional<Notification> findByExternalId(String externalId);
}
