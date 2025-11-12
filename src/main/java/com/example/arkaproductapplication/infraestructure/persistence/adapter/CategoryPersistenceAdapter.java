package com.example.arkaproductapplication.infraestructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import com.example.arkaproductapplication.domain.model.Category;
import com.example.arkaproductapplication.domain.port.out.CategoryRepositoryPort;
import com.example.arkaproductapplication.infraestructure.persistence.mapper.CategoryMapper;
import com.example.arkaproductapplication.infraestructure.persistence.repository.CategoryJpaRepository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategoryPersistenceAdapter implements CategoryRepositoryPort {

    private final CategoryJpaRepository categoryJpaRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public Category save(Category category) {
        return categoryMapper.toDomain(
                categoryJpaRepository.save(categoryMapper.toEntity(category))
        );
    }

    @Override
    public Optional<Category> findById(Long id) {
        return categoryJpaRepository.findById(id).map(categoryMapper::toDomain);
    }

    @Override
    public Optional<Category> findByName(String name) {
        return categoryJpaRepository.findByNameIgnoreCase(name).map(categoryMapper::toDomain);
    }

    @Override
    public List<Category> findAll() {
        return categoryJpaRepository.findAll()
                .stream()
                .map(categoryMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        categoryJpaRepository.deleteById(id);
    }
}
