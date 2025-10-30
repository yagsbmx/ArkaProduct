package com.example.arkaproduct.infraestructure.persistence.mapper;

import com.example.arkaproduct.domain.model.Brand;
import com.example.arkaproduct.infraestructure.persistence.entity.BrandEntity;
import org.springframework.stereotype.Component;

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
