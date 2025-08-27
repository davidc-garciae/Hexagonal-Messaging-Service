package com.pragma.powerup.application.dto;

import java.time.OffsetDateTime;

public class NotificationResponseDto {
  private String status;
  private String messageId;
  private OffsetDateTime timestamp;

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getMessageId() {
    return messageId;
  }

  public void setMessageId(String messageId) {
    this.messageId = messageId;
  }

  public OffsetDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(OffsetDateTime timestamp) {
    this.timestamp = timestamp;
  }
}
