package com.pragma.powerup.infrastructure.out.jpa.mapper;

import com.pragma.powerup.domain.model.Notification;
import com.pragma.powerup.infrastructure.out.jpa.entity.NotificationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface INotificationEntityMapper {
  NotificationEntity toEntity(Notification model);

  Notification toModel(NotificationEntity entity);
}
