package com.example.arkaproduct.infraestructure.web.mapper;

import com.example.arkaproduct.domain.model.Brand;
import com.example.arkaproduct.infraestructure.web.dto.BrandRequestDto;
import com.example.arkaproduct.infraestructure.web.dto.BrandResponseDto;
import org.springframework.stereotype.Component;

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
