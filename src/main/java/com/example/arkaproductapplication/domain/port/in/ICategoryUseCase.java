package com.example.arkaproductapplication.domain.port.in;

import java.util.List;
import java.util.Optional;

import com.example.arkaproductapplication.domain.model.Category;

public interface ICategoryUseCase {

    Category createCategory(Category category);
    Optional<Category> getCategoryById(Long id);
    List<Category> getAllCategories();
    Category updateCategoryById(Long id, Category category);
    void deleteCategoryById(Long id);
    Optional<Category> getCategoryByName(String name);
}
