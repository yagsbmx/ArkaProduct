package com.example.arkaproductapplication.infraestructure.web.mapper;

import org.springframework.stereotype.Component;

import com.example.arkaproductapplication.infraestructure.web.dto.UserDto;

@Component
public class UserDtoMapper {

    public UserDto toDto(Long id, String name, String email) {
        return new UserDto(id, name, email);
    }
}
