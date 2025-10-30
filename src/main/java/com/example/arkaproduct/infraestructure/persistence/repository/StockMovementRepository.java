package com.example.arkaproduct.infraestructure.persistence.repository;

import com.example.arkaproduct.infraestructure.persistence.entity.StockMovementEntity;
import com.example.arkaproduct.infraestructure.persistence.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovementEntity, Long> {
    Page<StockMovementEntity> findByProduct(ProductEntity product, Pageable pageable);
}