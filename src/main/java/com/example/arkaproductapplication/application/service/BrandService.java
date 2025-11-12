package com.example.arkaproductapplication.application.service;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.arkaproductapplication.domain.model.Brand;
import com.example.arkaproductapplication.domain.port.in.IBrandUseCase;
import com.example.arkaproductapplication.domain.port.out.BrandRepositoryPort;

@Service
@RequiredArgsConstructor
public class BrandService implements IBrandUseCase {

    private final BrandRepositoryPort brandRepositoryPort;

    @Override
    @Transactional
    public Brand createBrand(Brand brand) {
        brandRepositoryPort.findByName(brand.getName()).ifPresent(b -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La marca ya existe: " + brand.getName());
        });
        return brandRepositoryPort.save(brand);
    }

    @Override
    public Optional<Brand> getBrandById(Long id) {
        return brandRepositoryPort.findById(id);
    }

    @Override
    public List<Brand> getAllBrands() {
        return brandRepositoryPort.findAll();
    }

    @Override
    @Transactional
    public Brand updateBrandById(Long id, Brand brand) {
        return brandRepositoryPort.findById(id)
                .map(existing -> {
                    Brand toSave = new Brand(existing.getId(), brand.getName());
                    return brandRepositoryPort.save(toSave);
                })
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "La marca con id " + id + " no existe"));
    }

    @Override
    @Transactional
    public void deleteBrandById(Long id) {
        brandRepositoryPort.deleteById(id);
    }

    @Override
    public Optional<Brand> getBrandByName(String name) {
        return brandRepositoryPort.findByName(name);
    }
}
