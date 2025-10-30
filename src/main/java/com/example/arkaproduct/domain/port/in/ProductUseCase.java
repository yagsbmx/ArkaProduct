package com.example.arkaproduct.domain.port.in;

import com.example.arkaproduct.domain.model.Product;
import java.util.List;
import java.util.Optional;

public interface ProductUseCase {

    Product createProduct(Product product);
    List<Product> getAllProducts();
    Optional<Product> getProductById(Long id);
    Product updateProduct(Long productId, Product product);
    void deleteProductById(Long id);

    void decrementStock(Long productId, int quantity);
    void incrementStock(Long productId, int quantity);
    boolean isAvailable(Long productId, int quantity);
}

