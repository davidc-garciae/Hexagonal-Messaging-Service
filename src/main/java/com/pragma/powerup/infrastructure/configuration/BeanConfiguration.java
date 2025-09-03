package com.pragma.powerup.infrastructure.configuration;

import com.pragma.powerup.domain.port.in.SendSmsUseCase;
import com.pragma.powerup.domain.port.out.SmsProviderPort;
import com.pragma.powerup.domain.port.out.UserServicePort;
import com.pragma.powerup.domain.service.SmsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public SendSmsUseCase sendSmsUseCase(SmsProviderPort smsProviderPort, UserServicePort userServicePort) {
        return new SmsService(smsProviderPort, userServicePort);
    }
}
