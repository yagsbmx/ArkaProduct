package com.example.arkaproduct.infraestructure.persistence.mapper;

import com.example.arkaproduct.domain.model.Product;
import com.example.arkaproduct.infraestructure.persistence.entity.ProductEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductMapper {

    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;

    public Product toDomain(ProductEntity entity) {
        if (entity == null) {
            return null;
        }
        return Product.builder()
                .id(entity.getId())
                .name(entity.getName())
                .category(categoryMapper.toDomain(entity.getCategory()))
                .brand(brandMapper.toDomain(entity.getBrand()))
                .description(entity.getDescription())
                .price(entity.getPrice())
                .stock(entity.getStock())
                .productStatus(entity.getProductStatus()) 
                .build();
    }

    public ProductEntity toEntity(Product product) {
        if (product == null) {
            return null;
        }
        return ProductEntity.builder()
                .id(product.getId())
                .name(product.getName())
                .category(categoryMapper.toEntity(product.getCategory()))
                .brand(brandMapper.toEntity(product.getBrand()))
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .productStatus(product.getProductStatus()) 
                .build();
    }
}
