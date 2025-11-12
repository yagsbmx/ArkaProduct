package com.example.arkaproductapplication.infraestructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.example.arkaproductapplication.domain.model.Category;
import com.example.arkaproductapplication.infraestructure.persistence.entity.CategoryEntity;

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
