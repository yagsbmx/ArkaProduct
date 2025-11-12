package com.example.arkaproductapplication.infraestructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import com.example.arkaproductapplication.domain.model.Product;
import com.example.arkaproductapplication.infraestructure.persistence.entity.ProductEntity;

@Component
@RequiredArgsConstructor
public class ProductMapper {

    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;

    public Product toDomain(ProductEntity entity) {
        if (entity == null) return null;
        return Product.builder()
                .id(entity.getId())
                .name(entity.getName())
                .category(entity.getCategory() != null ? categoryMapper.toDomain(entity.getCategory()) : null)
                .brand(entity.getBrand() != null ? brandMapper.toDomain(entity.getBrand()) : null)
                .description(entity.getDescription())
                .price(entity.getPrice())
                .stock(entity.getStock())
                .productStatus(entity.getProductStatus())
                .createdBy(entity.getCreatedBy())
                .build();
    }

    public ProductEntity toEntity(Product product) {
        if (product == null) return null;
        return ProductEntity.builder()
                .id(product.getId())
                .name(product.getName())
                .category(product.getCategory() != null ? categoryMapper.toEntity(product.getCategory()) : null)
                .brand(product.getBrand() != null ? brandMapper.toEntity(product.getBrand()) : null)
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .productStatus(product.getProductStatus())
                .createdBy(product.getCreatedBy())
                .build();
    }

    public void updateEntityFromDomain(Product source, ProductEntity target) {
        if (source == null || target == null) return;
        if (source.getName() != null) target.setName(source.getName());
        if (source.getDescription() != null) target.setDescription(source.getDescription());
        if (source.getPrice() != null) target.setPrice(source.getPrice());
        if (source.getStock() != null) target.setStock(source.getStock());
        if (source.getProductStatus() != null) target.setProductStatus(source.getProductStatus());
        if (source.getCreatedBy() != null) target.setCreatedBy(source.getCreatedBy());
    }
}
