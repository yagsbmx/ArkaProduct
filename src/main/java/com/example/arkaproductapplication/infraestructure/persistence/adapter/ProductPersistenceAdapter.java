package com.example.arkaproductapplication.infraestructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.arkaproductapplication.domain.model.Product;
import com.example.arkaproductapplication.domain.port.out.ProductRepositoryPort;
import com.example.arkaproductapplication.infraestructure.persistence.entity.ProductEntity;
import com.example.arkaproductapplication.infraestructure.persistence.mapper.ProductMapper;
import com.example.arkaproductapplication.infraestructure.persistence.repository.BrandJpaRepository;
import com.example.arkaproductapplication.infraestructure.persistence.repository.CategoryJpaRepository;
import com.example.arkaproductapplication.infraestructure.persistence.repository.ProductJpaRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProductPersistenceAdapter implements ProductRepositoryPort {
    private final ProductJpaRepository productJpaRepository;
    private final BrandJpaRepository brandJpaRepository;
    private final CategoryJpaRepository categoryJpaRepository;
    private final ProductMapper productMapper;
    
    @Override
    public Optional<Product> findById(Long id) {
        return productJpaRepository.findById(id).map(productMapper::toDomain);
    }

    @Override
    public List<Product> findAll() {
        return productJpaRepository.findAll().stream().map(productMapper::toDomain).toList();
    }

    @Override
    @Transactional
    public Product save(Product product) {
        if (product.getId() == null) {
            ProductEntity entity = productMapper.toEntity(product);
            if (product.getBrand() != null && product.getBrand().getId() != null) {
                entity.setBrand(brandJpaRepository.getReferenceById(product.getBrand().getId()));
            }
            if (product.getCategory() != null && product.getCategory().getId() != null) {
                entity.setCategory(categoryJpaRepository.getReferenceById(product.getCategory().getId()));
            }
            entity.setId(null);
            ProductEntity saved = productJpaRepository.save(entity);
            return productMapper.toDomain(saved);
        } else {
            ProductEntity entity = productJpaRepository.findById(product.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
            productMapper.updateEntityFromDomain(product, entity);
            if (product.getBrand() != null && product.getBrand().getId() != null) {
                entity.setBrand(brandJpaRepository.getReferenceById(product.getBrand().getId()));
            }
            if (product.getCategory() != null && product.getCategory().getId() != null) {
                entity.setCategory(categoryJpaRepository.getReferenceById(product.getCategory().getId()));
            }
            ProductEntity saved = productJpaRepository.save(entity);
            return productMapper.toDomain(saved);
        }
    }

    @Override
    public void deleteById(Long id) {
        productJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return productJpaRepository.existsById(id);
    }
}
