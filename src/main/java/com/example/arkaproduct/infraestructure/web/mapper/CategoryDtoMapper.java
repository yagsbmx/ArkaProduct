package com.example.arkaproduct.infraestructure.web.mapper;

import com.example.arkaproduct.domain.model.Category;
import com.example.arkaproduct.infraestructure.web.dto.CategoryRequestDto;
import com.example.arkaproduct.infraestructure.web.dto.CategoryResponseDto;
import org.springframework.stereotype.Component;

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
