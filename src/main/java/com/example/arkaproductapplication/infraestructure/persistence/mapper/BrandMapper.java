package com.example.arkaproductapplication.infraestructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.example.arkaproductapplication.domain.model.Brand;
import com.example.arkaproductapplication.infraestructure.persistence.entity.BrandEntity;

@Component
public class BrandMapper {
    public Brand toDomain(BrandEntity entity){
        return new Brand(
                entity.getId(),
                entity.getName()
        );
    }

    public BrandEntity toEntity(Brand domain){
        return new BrandEntity(
                domain.getId(),
                domain.getName()
        );
    }
}
