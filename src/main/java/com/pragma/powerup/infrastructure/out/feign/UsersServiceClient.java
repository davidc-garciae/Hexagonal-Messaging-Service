package com.pragma.powerup.infrastructure.out.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "users-service", url = "${microservices.users.url:http://localhost:8081}")
public interface UsersServiceClient {

    @GetMapping("/api/v1/usuarios/{id}")
    UserResponse getUser(@PathVariable("id") Long id);

    class UserResponse {
        public Long id;
        public String celular; // phone number

        public String getCelular() {
            return celular;
        }
    }
}
