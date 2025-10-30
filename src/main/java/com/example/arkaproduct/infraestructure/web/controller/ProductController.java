package com.example.arkaproduct.infraestructure.web.controller;

import com.example.arkaproduct.domain.model.Product;
import com.example.arkaproduct.domain.port.in.ProductUseCase;
import com.example.arkaproduct.infraestructure.web.dto.ProductRequestDto;
import com.example.arkaproduct.infraestructure.web.dto.ProductResponseDto;
import com.example.arkaproduct.infraestructure.web.mapper.ProductDtoMapper;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductUseCase useCase;
    private final ProductDtoMapper mapper;

    @PostMapping("/create")
    public ResponseEntity<ProductResponseDto> createProduct(@Valid @RequestBody ProductRequestDto productRequestDto) {
        Product product = mapper.requestToDomain(productRequestDto);
        Product saved = useCase.createProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.domainToResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getProductById(@PathVariable("id") Long id) {
        Optional<Product> maybe = useCase.getProductById(id);
        return maybe
            .map(p -> ResponseEntity.ok(mapper.domainToResponse(p)))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDto>> getAllProducts() {
        List<Product> products = useCase.getAllProducts();
        List<ProductResponseDto> dtos = products.stream().map(mapper::domainToResponse).toList();
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ProductResponseDto> updateProductById(@PathVariable("id") Long id,
                                                                @Valid @RequestBody ProductRequestDto productRequestDto) {
        Product toUpdate = mapper.requestToDomain(productRequestDto);
        Product updated = useCase.updateProduct(id, toUpdate);
        return ResponseEntity.ok(mapper.domainToResponse(updated));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteProductById(@PathVariable("id") Long id) {
        useCase.deleteProductById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/available")
    public ResponseEntity<Boolean> isAvailable(@PathVariable("id") Long id,
                                               @RequestParam("quantity") int quantity) {
        return ResponseEntity.ok(useCase.isAvailable(id, quantity));
    }

    @PutMapping("/update/stock/{id}/increment")
    public ResponseEntity<Void> incrementStock(@PathVariable("id") Long id,
                                               @RequestParam("quantity") int quantity) {
        useCase.incrementStock(id, quantity);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/update/stock/{id}/decrement")
    public ResponseEntity<Void> decrementStock(@PathVariable("id") Long id,
                                               @RequestParam("quantity") int quantity) {
        useCase.decrementStock(id, quantity);
        return ResponseEntity.noContent().build();
    }
}
