package com.example.arkaproduct.domain.port.out;

import com.example.arkaproduct.domain.model.Brand;
import java.util.List;
import java.util.Optional;

public interface BrandRepositoryPort {
    Brand save(Brand brand);
    Optional<Brand> findById(Long id);
    Optional<Brand> findByName(String name);
    List<Brand> findAll();
    void deleteById(Long id);
}
