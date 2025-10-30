package com.example.arkaproduct.domain.port.in;

import com.example.arkaproduct.domain.model.Brand;
import java.util.List;
import java.util.Optional;

public interface IBrandUseCase {

    Brand createBrand(Brand brand);
    Optional<Brand> getBrandById(Long id);
    List<Brand> getAllBrands();
    Brand updateBrandById(Long id, Brand brand);
    void deleteBrandById(Long id);
    Optional<Brand> getBrandByName(String name);
}

