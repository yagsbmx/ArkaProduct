package com.example.arkaproductapplication.infraestructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.arkaproductapplication.infraestructure.persistence.entity.CategoryEntity;

import java.util.Optional;

public interface CategoryJpaRepository extends JpaRepository<CategoryEntity, Long> {
    Optional<CategoryEntity> findByNameIgnoreCase(String name);
}
