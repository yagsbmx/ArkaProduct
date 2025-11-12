package com.example.arkaproductapplication.infraestructure.web.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.arkaproductapplication.domain.model.Category;
import com.example.arkaproductapplication.domain.port.in.ICategoryUseCase;
import com.example.arkaproductapplication.infraestructure.web.dto.CategoryRequestDto;
import com.example.arkaproductapplication.infraestructure.web.dto.CategoryResponseDto;
import com.example.arkaproductapplication.infraestructure.web.mapper.CategoryDtoMapper;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final ICategoryUseCase useCase;
    private final CategoryDtoMapper mapper;

    @PostMapping("/create")
    public ResponseEntity<CategoryResponseDto> createCategory(@Valid @RequestBody CategoryRequestDto categoryRequestDto) {
        Category category = mapper.requestToDomain(categoryRequestDto);
        Category saved = useCase.createCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.domainToResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseDto> getCategoryById(@PathVariable("id") Long id) {
        Optional<Category> maybeCategory = useCase.getCategoryById(id);
        return maybeCategory
                .map(category -> ResponseEntity.ok(mapper.domainToResponse(category)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponseDto>> getAllCategories() {
        List<Category> categories = useCase.getAllCategories();
        List<CategoryResponseDto> responseDtos = categories.stream()
                .map(mapper::domainToResponse)
                .toList();
        return ResponseEntity.ok(responseDtos);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<CategoryResponseDto> updateCategoryById(@PathVariable("id") Long id,
                                                                  @Valid @RequestBody CategoryRequestDto categoryRequestDto) {
        Category category = mapper.requestToDomain(categoryRequestDto);
        Category updated = useCase.updateCategoryById(id, category);
        return ResponseEntity.ok(mapper.domainToResponse(updated));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteCategoryById(@PathVariable("id") Long id) {
        useCase.deleteCategoryById(id);
        return ResponseEntity.noContent().build();
    }
}
