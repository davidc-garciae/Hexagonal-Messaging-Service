package com.pragma.powerup.infrastructure.configuration;

import com.pragma.powerup.domain.spi.INotificationPersistencePort;
import com.pragma.powerup.domain.spi.ISMSProviderPort;
import com.pragma.powerup.domain.spi.IUserServicePort;
import com.pragma.powerup.domain.usecase.ProcessOrderReadyEventUseCase;
import com.pragma.powerup.domain.usecase.SendSMSUseCase;
import com.pragma.powerup.infrastructure.out.jpa.adapter.NotificationJpaAdapter;
import com.pragma.powerup.infrastructure.out.jpa.mapper.INotificationEntityMapper;
import com.pragma.powerup.infrastructure.out.jpa.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {

    private final NotificationRepository notificationRepository;
    private final INotificationEntityMapper notificationEntityMapper;
    private final ISMSProviderPort smsProviderPort;
    private final IUserServicePort userServicePort;

    @Bean
    public INotificationPersistencePort notificationPersistencePort() {
        return new NotificationJpaAdapter(notificationRepository, notificationEntityMapper);
    }

    @Bean
    public SendSMSUseCase sendSMSUseCase() {
        return new SendSMSUseCase(smsProviderPort, notificationPersistencePort());
    }

    @Bean
    public ProcessOrderReadyEventUseCase processOrderReadyEventUseCase() {
        return new ProcessOrderReadyEventUseCase(sendSMSUseCase(), userServicePort);
    }
}
