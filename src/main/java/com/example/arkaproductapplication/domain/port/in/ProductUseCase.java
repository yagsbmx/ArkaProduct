package com.example.arkaproductapplication.domain.port.in;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import com.example.arkaproductapplication.application.common.ServiceResult;
import com.example.arkaproductapplication.domain.model.Product;

public interface ProductUseCase {
    ServiceResult<Product> createProduct(Product product);
    ServiceResult<List<Product>> getAllProducts();
    ServiceResult<Optional<Product>> getProductById(Long id);
    ServiceResult<Product> updateProduct(Long productId, Product product);
    ServiceResult<Void> deleteProductById(Long id);
    Optional<BigDecimal> getPrice(Long id);

    ServiceResult<Void> decrementStock(Long productId, int quantity);
    ServiceResult<Void> incrementStock(Long productId, int quantity);
    ServiceResult<Boolean> isAvailable(Long productId, int quantity);

    default ServiceResult<Void> incrementStock(Long productId, int quantity, String reason) {
        return incrementStock(productId, quantity);
    }

    default ServiceResult<Void> decrementStock(Long productId, int quantity, String reason) {
        return decrementStock(productId, quantity);
    }
}

