package com.example.arkaproduct.application.service;

import com.example.arkaproduct.domain.enums.ProductStatus;
import com.example.arkaproduct.domain.model.Product;
import com.example.arkaproduct.domain.port.in.ProductUseCase;
import com.example.arkaproduct.domain.port.out.ProductRepositoryPort;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCase {

    private final ProductRepositoryPort productRepositoryPort;

    @Override
    @Transactional
    public Product createProduct(Product product) {
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product cannot be null");
        }
        product.setProductStatus(ProductStatus.ACTIVE);
        return productRepositoryPort.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepositoryPort.findAll()
                .stream()
                .filter(p -> p.getProductStatus() == ProductStatus.ACTIVE)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> getProductById(Long id) {
        return productRepositoryPort.findById(id)
                .filter(p -> p.getProductStatus() == ProductStatus.ACTIVE);
    }

    @Override
    @Transactional
    public Product updateProduct(Long productId, Product product) {
        Product existing = productRepositoryPort.findById(productId)
                .filter(p -> p.getProductStatus() == ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        // Actualiza solo campos editables (ajusta según tu necesidad)
        existing.setName(product.getName());
        existing.setDescription(product.getDescription());
        existing.setPrice(product.getPrice());
        if (product.getBrand() != null) {
            existing.setBrand(product.getBrand());
        }
        if (product.getCategory() != null) {
            existing.setCategory(product.getCategory());
        }
        if (product.getStock() != null) {
            existing.setStock(product.getStock());
        }

        return productRepositoryPort.save(existing);
    }

    @Override
    @Transactional
    public void deleteProductById(Long id) {
        // Soft delete: si no existe/activo, 404 para coherencia REST
        Product existing = productRepositoryPort.findById(id)
                .filter(p -> p.getProductStatus() == ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        existing.setProductStatus(ProductStatus.INACTIVE);
        productRepositoryPort.save(existing);
    }

    @Override
    @Transactional
    public void decrementStock(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity must be > 0");
        }
        Product product = productRepositoryPort.findById(productId)
                .filter(p -> p.getProductStatus() == ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        Integer current = Optional.ofNullable(product.getStock()).orElse(0);
        if (current < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock");
        }
        product.setStock(current - quantity);
        productRepositoryPort.save(product);
    }

    @Override
    @Transactional
    public void incrementStock(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity must be > 0");
        }
        Product product = productRepositoryPort.findById(productId)
                .filter(p -> p.getProductStatus() == ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        Integer current = Optional.ofNullable(product.getStock()).orElse(0);
        product.setStock(current + quantity);
        productRepositoryPort.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isAvailable(Long productId, int quantity) {
        if (quantity <= 0) return false;
        return productRepositoryPort.findById(productId)
                .filter(p -> p.getProductStatus() == ProductStatus.ACTIVE)
                .map(p -> Optional.ofNullable(p.getStock()).orElse(0) >= quantity)
                .orElse(false);
    }
    
}
