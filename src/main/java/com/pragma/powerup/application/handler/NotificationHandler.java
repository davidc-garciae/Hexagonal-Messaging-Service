package com.pragma.powerup.application.handler;

import com.pragma.powerup.application.dto.NotificationResponseDto;
import com.pragma.powerup.application.dto.SMSRequestDto;

public interface NotificationHandler {
  NotificationResponseDto sendTestSMS(SMSRequestDto requestDto);
}
