package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.NotificationResponseDto;
import com.pragma.powerup.application.dto.SMSRequestDto;
import com.pragma.powerup.application.handler.NotificationHandler;
import com.pragma.powerup.application.mapper.INotificationMapper;
import com.pragma.powerup.domain.usecase.SendSMSUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationHandlerImpl implements NotificationHandler {

  private final SendSMSUseCase sendSMSUseCase;
  private final INotificationMapper notificationMapper;

  @Override
  public NotificationResponseDto sendTestSMS(SMSRequestDto requestDto) {
    var notification =
        sendSMSUseCase.send(
            "test-" + System.currentTimeMillis(),
            requestDto.getPhoneNumber(),
            requestDto.getMessage());
    return notificationMapper.toResponse(notification);
  }
}
