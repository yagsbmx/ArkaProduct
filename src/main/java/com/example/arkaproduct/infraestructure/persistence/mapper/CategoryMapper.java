package com.example.arkaproduct.infraestructure.persistence.mapper;

import com.example.arkaproduct.domain.model.Category;
import com.example.arkaproduct.infraestructure.persistence.entity.CategoryEntity;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public Category toDomain(CategoryEntity entity){
        return new Category(
                entity.getId(),
                entity.getName()
        );
    }

    public CategoryEntity toEntity(Category domain){
        return new CategoryEntity(
                domain.getId(),
                domain.getName()
        );
    }
}
