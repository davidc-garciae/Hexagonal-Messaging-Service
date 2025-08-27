package com.pragma.powerup.domain.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.pragma.powerup.domain.spi.IUserServicePort;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProcessOrderReadyEventUseCaseTest {

    @Test
    @DisplayName("Resuelve teléfono y delega a SendSMSUseCase")
    void resolvesPhoneAndSends() {
        SendSMSUseCase send = mock(SendSMSUseCase.class);
        IUserServicePort users = mock(IUserServicePort.class);
        when(users.findCustomerPhoneNumber(10L)).thenReturn(Optional.of("+57300"));
        ProcessOrderReadyEventUseCase uc = new ProcessOrderReadyEventUseCase(send, users);
        uc.process("evt-10", 77L, 10L, "1234");
        verify(send).send(eq("evt-10"), eq("+57300"), contains("77"));
    }

    @Test
    @DisplayName("Si no hay teléfono → IllegalStateException")
    void missingPhoneThrows() {
        SendSMSUseCase send = mock(SendSMSUseCase.class);
        IUserServicePort users = mock(IUserServicePort.class);
        when(users.findCustomerPhoneNumber(10L)).thenReturn(Optional.empty());
        ProcessOrderReadyEventUseCase uc = new ProcessOrderReadyEventUseCase(send, users);
        assertThatThrownBy(() -> uc.process("evt-11", 88L, 10L, "1234"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("phone");
        verifyNoInteractions(send);
    }
}
