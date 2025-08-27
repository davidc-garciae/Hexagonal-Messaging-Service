package com.pragma.powerup.infrastructure.out.feign.adapter;

import com.pragma.powerup.domain.spi.IUserServicePort;
import com.pragma.powerup.infrastructure.out.feign.UsersServiceClient;
import feign.FeignException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsersServiceAdapter implements IUserServicePort {

    private final UsersServiceClient client;

    @Override
    public Optional<String> findCustomerPhoneNumber(Long customerId) {
        try {
            var user = client.getUser(customerId);
            return Optional.ofNullable(user).map(UsersServiceClient.UserResponse::getCelular);
        } catch (FeignException.NotFound e) {
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
