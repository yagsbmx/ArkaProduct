package com.example.arkaproductapplication.domain.port.out;

import java.util.List;
import java.util.Optional;

import com.example.arkaproductapplication.domain.model.Category;

public interface CategoryRepositoryPort {
    Category save(Category category);
    Optional<Category> findById(Long id);
    Optional<Category> findByName(String name);
    List<Category> findAll();
    void deleteById(Long id);
}
