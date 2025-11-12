package com.example.arkaproductapplication.infraestructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import com.example.arkaproductapplication.domain.model.Brand;
import com.example.arkaproductapplication.domain.port.out.BrandRepositoryPort;
import com.example.arkaproductapplication.infraestructure.persistence.mapper.BrandMapper;
import com.example.arkaproductapplication.infraestructure.persistence.repository.BrandJpaRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BrandPersistenceAdapter implements BrandRepositoryPort {

    private final BrandJpaRepository brandJpaRepository;
    private final BrandMapper brandMapper;

    @Override
    public Brand save(Brand brand) {
        return brandMapper.toDomain(
                brandJpaRepository.save(brandMapper.toEntity(brand))
        );
    }

    @Override
    public Optional<Brand> findById(Long id) {
        return brandJpaRepository.findById(id).map(brandMapper::toDomain);
    }

    @Override
    public Optional<Brand> findByName(String name) {
        return brandJpaRepository.findByNameIgnoreCase(name).map(brandMapper::toDomain);
    }

    @Override
    public List<Brand> findAll() {
        return brandJpaRepository.findAll()
                .stream()
                .map(brandMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        brandJpaRepository.deleteById(id);
    }
}
