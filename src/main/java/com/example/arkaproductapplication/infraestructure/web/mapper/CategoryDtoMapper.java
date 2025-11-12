package com.example.arkaproductapplication.infraestructure.web.mapper;

import org.springframework.stereotype.Component;

import com.example.arkaproductapplication.domain.model.Category;
import com.example.arkaproductapplication.infraestructure.web.dto.CategoryRequestDto;
import com.example.arkaproductapplication.infraestructure.web.dto.CategoryResponseDto;

@Component
public class CategoryDtoMapper {
    public CategoryResponseDto domainToResponse(Category category){
        return new CategoryResponseDto(
                category.getId(),
                category.getName()
        );
    }
    public Category requestToDomain(CategoryRequestDto dto) {
        return new Category(
                dto.getId(),
                dto.getName()
        );
    }
}
