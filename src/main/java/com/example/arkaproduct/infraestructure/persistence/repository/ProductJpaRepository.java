package com.example.arkaproduct.infraestructure.persistence.repository;

import com.example.arkaproduct.infraestructure.persistence.entity.ProductEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, Long> {
        List<ProductEntity> findByStockLessThanEqual(Integer stock);

}
