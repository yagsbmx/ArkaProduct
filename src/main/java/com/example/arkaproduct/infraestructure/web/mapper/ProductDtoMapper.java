package com.example.arkaproduct.infraestructure.web.mapper;

import com.example.arkaproduct.domain.model.Brand;
import com.example.arkaproduct.domain.model.Category;
import com.example.arkaproduct.domain.model.Product;
import com.example.arkaproduct.domain.port.in.IBrandUseCase;
import com.example.arkaproduct.domain.port.in.ICategoryUseCase;
import com.example.arkaproduct.infraestructure.web.dto.ProductRequestDto;
import com.example.arkaproduct.infraestructure.web.dto.ProductResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class ProductDtoMapper {

    private final ICategoryUseCase categoryUseCase;
    private final IBrandUseCase brandUseCase;

    public ProductResponseDto domainToResponse(Product product) {
        if (product == null) {
            return null;
        }
        return new ProductResponseDto(
                product.getId(),
                product.getName(),
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getBrand() != null ? product.getBrand().getName() : null,
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getProductStatus()
        );
    }

    public Product requestToDomain(ProductRequestDto dto) {
        if (dto == null) {
            return null;
        }

        Category category = categoryUseCase.getCategoryById(dto.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Category with id " + dto.getCategoryId() + " not found"));

        Brand brand = brandUseCase.getBrandById(dto.getBrandId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Brand with id " + dto.getBrandId() + " not found"));

        return Product.builder()
                .id(dto.getId())
                .name(dto.getName())
                .category(category)
                .brand(brand)
                .description(dto.getDescription())
                .price(dto.getPrice())
                .stock(dto.getStock())
                .productStatus(dto.getProductStatus())
                .build();
    }
}
