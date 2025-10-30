package com.example.arkaproduct.infraestructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import com.example.arkaproduct.infraestructure.persistence.repository.ProductJpaRepository;
import org.springframework.stereotype.Component;

import com.example.arkaproduct.domain.model.Product;
import com.example.arkaproduct.domain.port.out.ProductRepositoryPort;
import com.example.arkaproduct.infraestructure.persistence.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProductPersistenceAdapter implements ProductRepositoryPort {
    private final ProductJpaRepository productJpaRepository;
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
    public Product save(Product product) {
       return productMapper.toDomain(productJpaRepository.save(productMapper.toEntity(product)));
            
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
