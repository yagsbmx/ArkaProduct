package com.example.arkaproductapplication.infraestructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.arkaproductapplication.infraestructure.persistence.entity.BrandEntity;

import java.util.Optional;

public interface BrandJpaRepository extends JpaRepository<BrandEntity, Long> {
    Optional<BrandEntity> findByNameIgnoreCase(String name);
}


