package com.pragma.powerup.domain.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.pragma.powerup.domain.model.Notification;
import com.pragma.powerup.domain.spi.INotificationPersistencePort;
import com.pragma.powerup.domain.spi.ISMSProviderPort;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SendSMSUseCaseTest {

    @Test
    @DisplayName("Idempotencia: mismo eventId retorna guardado y no reenvía")
    void idempotency_sameEventId() {
        ISMSProviderPort provider = mock(ISMSProviderPort.class);
        INotificationPersistencePort repo = mock(INotificationPersistencePort.class);

        Notification saved = new Notification();
        saved.setExternalId("evt-1");
        when(repo.findByExternalId("evt-1")).thenReturn(Optional.of(saved));

        SendSMSUseCase uc = new SendSMSUseCase(provider, repo);
        Notification result = uc.send("evt-1", "+57300", "msg");

        assertThat(result).isSameAs(saved);
        verifyNoInteractions(provider);
    }

    @Test
    @DisplayName("Twilio ok → guarda SENT con messageId")
    void provider_ok() throws Exception {
        ISMSProviderPort provider = mock(ISMSProviderPort.class);
        INotificationPersistencePort repo = mock(INotificationPersistencePort.class);

        when(repo.findByExternalId("evt-2")).thenReturn(Optional.empty());
        when(provider.send(anyString(), anyString())).thenReturn("sid-123");
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SendSMSUseCase uc = new SendSMSUseCase(provider, repo);
        Notification result = uc.send("evt-2", "+57300", "msg");

        assertThat(result.getStatus()).isEqualTo("SENT");
        assertThat(result.getProviderMessageId()).isEqualTo("sid-123");
    }

    @Test
    @DisplayName("Provider falla → guarda FAILED")
    void provider_fail() throws Exception {
        ISMSProviderPort provider = mock(ISMSProviderPort.class);
        INotificationPersistencePort repo = mock(INotificationPersistencePort.class);
        when(repo.findByExternalId("evt-3")).thenReturn(Optional.empty());
        when(provider.send(anyString(), anyString())).thenThrow(new RuntimeException("boom"));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SendSMSUseCase uc = new SendSMSUseCase(provider, repo);
        Notification result = uc.send("evt-3", "+57300", "msg");

        assertThat(result.getStatus()).isEqualTo("FAILED");
    }
}
