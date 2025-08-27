package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.NotificationResponseDto;
import com.pragma.powerup.application.dto.SMSRequestDto;
import com.pragma.powerup.application.handler.NotificationHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

  private final NotificationHandler notificationHandler;

  @Operation(summary = "Send test SMS (ADMIN)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "SMS sent or queued"),
      @ApiResponse(responseCode = "400", description = "Invalid request")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping("/test-sms")
  public ResponseEntity<NotificationResponseDto> sendTestSMS(
      @Valid @RequestBody SMSRequestDto requestDto) {
    return ResponseEntity.ok(notificationHandler.sendTestSMS(requestDto));
  }
}
