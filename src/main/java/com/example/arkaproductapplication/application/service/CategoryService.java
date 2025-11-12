package com.example.arkaproductapplication.application.service;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.arkaproductapplication.domain.model.Category;
import com.example.arkaproductapplication.domain.port.in.ICategoryUseCase;
import com.example.arkaproductapplication.domain.port.out.CategoryRepositoryPort;

@Service
@RequiredArgsConstructor
public class CategoryService implements ICategoryUseCase {

    private final CategoryRepositoryPort categoryRepositoryPort;

    @Override
    @Transactional
    public Category createCategory(Category category) {
        categoryRepositoryPort.findByName(category.getName()).ifPresent(c -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoría ya existe: " + category.getName());
        });
        return categoryRepositoryPort.save(category);
    }

    @Override
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepositoryPort.findById(id);
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepositoryPort.findAll();
    }

    @Override
    @Transactional
    public Category updateCategoryById(Long id, Category category) {
        return categoryRepositoryPort.findById(id)
                .map(existing -> {
                    if (category.getName() != null && !category.getName().equalsIgnoreCase(existing.getName())) {
                        categoryRepositoryPort.findByName(category.getName()).ifPresent(c -> {
                            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoría ya existe: " + category.getName());
                        });
                    }
                    Category toSave = new Category(existing.getId(), category.getName());
                    return categoryRepositoryPort.save(toSave);
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La categoría con id " + id + " no existe"));
    }

    @Override
    @Transactional
    public void deleteCategoryById(Long id) {
        categoryRepositoryPort.deleteById(id);
    }

    @Override
    public Optional<Category> getCategoryByName(String name) {
        return categoryRepositoryPort.findByName(name);
    }
}
