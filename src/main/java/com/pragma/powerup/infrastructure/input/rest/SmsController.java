package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.SmsRequestDto;
import com.pragma.powerup.domain.port.in.SendSmsUseCase;
import com.pragma.powerup.infrastructure.security.RoleConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sms")
@RequiredArgsConstructor
public class SmsController {

  private final SendSmsUseCase sendSmsUseCase;

  @Operation(summary = "Send SMS notification (ADMIN/EMPLOYEE)")
  @ApiResponse(responseCode = "200", description = "SMS sent successfully")
  @ApiResponse(responseCode = "400", description = "Invalid request")
  @ApiResponse(responseCode = "403", description = "Access denied - insufficient permissions")
  @PostMapping
  @PreAuthorize("hasRole('" + RoleConstants.ADMIN + "') or hasRole('" + RoleConstants.EMPLOYEE + "')")
  public ResponseEntity<Void> sendSms(@Valid @RequestBody SmsRequestDto smsRequestDto) {
    sendSmsUseCase.sendSms(smsRequestDto.getPhone(), smsRequestDto.getMessage());
    return ResponseEntity.ok().build();
  }
}
