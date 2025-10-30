package com.example.arkaproduct.domain.port.in;

import com.example.arkaproduct.domain.model.Category;
import java.util.List;
import java.util.Optional;

public interface ICategoryUseCase {

    Category createCategory(Category category);
    Optional<Category> getCategoryById(Long id);
    List<Category> getAllCategories();
    Category updateCategoryById(Long id, Category category);
    void deleteCategoryById(Long id);
    Optional<Category> getCategoryByName(String name);
}
