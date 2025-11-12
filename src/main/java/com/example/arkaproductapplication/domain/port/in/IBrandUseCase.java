package com.example.arkaproductapplication.domain.port.in;

import java.util.List;
import java.util.Optional;

import com.example.arkaproductapplication.domain.model.Brand;

public interface IBrandUseCase {

    Brand createBrand(Brand brand);
    Optional<Brand> getBrandById(Long id);
    List<Brand> getAllBrands();
    Brand updateBrandById(Long id, Brand brand);
    void deleteBrandById(Long id);
    Optional<Brand> getBrandByName(String name);
}

