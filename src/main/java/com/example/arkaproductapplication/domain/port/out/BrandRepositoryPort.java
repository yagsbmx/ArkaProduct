package com.example.arkaproductapplication.domain.port.out;

import java.util.List;
import java.util.Optional;

import com.example.arkaproductapplication.domain.model.Brand;

public interface BrandRepositoryPort {
    Brand save(Brand brand);
    Optional<Brand> findById(Long id);
    Optional<Brand> findByName(String name);
    List<Brand> findAll();
    void deleteById(Long id);
}
