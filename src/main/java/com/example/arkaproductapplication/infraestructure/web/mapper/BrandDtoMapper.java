package com.example.arkaproductapplication.infraestructure.web.mapper;

import org.springframework.stereotype.Component;

import com.example.arkaproductapplication.domain.model.Brand;
import com.example.arkaproductapplication.infraestructure.web.dto.BrandRequestDto;
import com.example.arkaproductapplication.infraestructure.web.dto.BrandResponseDto;

@Component
public class BrandDtoMapper {
    public BrandResponseDto domainToResponse(Brand brand){
        return new BrandResponseDto(
                brand.getId(),
                brand.getName()
        );
    }
    public Brand requestToDomain(BrandRequestDto dto){
        return new Brand(
                dto.getId(),
                dto.getName()
        );
    }
}
