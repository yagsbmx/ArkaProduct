package com.example.arkaproduct.infraestructure.persistence.repository;

import com.example.arkaproduct.infraestructure.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, Long> {
}
