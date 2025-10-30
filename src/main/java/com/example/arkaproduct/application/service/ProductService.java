package com.example.arkaproduct.application.service;

import com.example.arkaproduct.application.StockAuditService;
import com.example.arkaproduct.domain.enums.ProductStatus;
import com.example.arkaproduct.domain.enums.StockChangeType;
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
    private final StockAuditService stockAuditService;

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

        Integer oldStockObj = existing.getStock();
        Integer newStockObj = product.getStock();

        existing.setName(product.getName());
        existing.setDescription(product.getDescription());
        existing.setPrice(product.getPrice());
        if (product.getBrand() != null) {
            existing.setBrand(product.getBrand());
        }
        if (product.getCategory() != null) {
            existing.setCategory(product.getCategory());
        }
        if (newStockObj != null) {
            existing.setStock(newStockObj);
        }

        Product saved = productRepositoryPort.save(existing);

        if (newStockObj != null && oldStockObj != null && !oldStockObj.equals(newStockObj)) {
            int oldStock = oldStockObj;
            int newStock = newStockObj;
            int delta = newStock - oldStock;
            StockChangeType type = delta >= 0 ? StockChangeType.INCREMENT : StockChangeType.DECREMENT;
            stockAuditService.recordChange(productId, oldStock, newStock, delta, type, "updateProduct");
        }

        return saved;
    }

    @Override
    @Transactional
    public void deleteProductById(Long id) {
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

        int oldStock = Optional.ofNullable(product.getStock()).orElse(0);
        if (oldStock < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock");
        }
        int newStock = oldStock - quantity;
        product.setStock(newStock);
        productRepositoryPort.save(product);

        stockAuditService.recordChange(
                productId, oldStock, newStock, -quantity, StockChangeType.DECREMENT, "decrementStock"
        );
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

        int oldStock = Optional.ofNullable(product.getStock()).orElse(0);
        int newStock = oldStock + quantity;
        product.setStock(newStock);
        productRepositoryPort.save(product);

        stockAuditService.recordChange(
                productId, oldStock, newStock, quantity, StockChangeType.INCREMENT, "incrementStock"
        );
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
