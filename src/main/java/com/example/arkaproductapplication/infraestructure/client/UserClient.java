package com.example.arkaproductapplication.infraestructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.arkaproductapplication.infraestructure.web.dto.UserDto;

@FeignClient(
        name = "user-service",
        path = "/api/users",
        configuration = UserFeignConfig.class
)
public interface UserClient {

    @GetMapping("/{id}")
    UserDto getUserById(@PathVariable("id") Long id);
}
