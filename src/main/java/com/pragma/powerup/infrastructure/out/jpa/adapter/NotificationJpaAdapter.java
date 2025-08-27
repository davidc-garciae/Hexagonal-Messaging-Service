package com.pragma.powerup.infrastructure.out.jpa.adapter;

import com.pragma.powerup.domain.model.Notification;
import com.pragma.powerup.domain.spi.INotificationPersistencePort;
import com.pragma.powerup.infrastructure.out.jpa.mapper.INotificationEntityMapper;
import com.pragma.powerup.infrastructure.out.jpa.repository.NotificationRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationJpaAdapter implements INotificationPersistencePort {

  private final NotificationRepository repository;
  private final INotificationEntityMapper mapper;

  @Override
  public Notification save(Notification notification) {
    var saved = repository.save(mapper.toEntity(notification));
    return mapper.toModel(saved);
  }

  @Override
  public Optional<Notification> findByExternalId(String externalId) {
    return repository.findByExternalId(externalId).map(mapper::toModel);
  }
}
