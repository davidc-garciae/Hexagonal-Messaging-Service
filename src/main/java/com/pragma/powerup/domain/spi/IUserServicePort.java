package com.pragma.powerup.domain.spi;

import java.util.Optional;

public interface IUserServicePort {
    Optional<String> findCustomerPhoneNumber(Long customerId);
}
