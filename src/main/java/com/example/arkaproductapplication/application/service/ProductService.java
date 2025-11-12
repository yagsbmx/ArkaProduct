package com.example.arkaproductapplication.application.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.arkaproductapplication.application.StockAuditService;
import com.example.arkaproductapplication.application.common.ServiceResult;
import com.example.arkaproductapplication.domain.enums.ProductStatus;
import com.example.arkaproductapplication.domain.enums.StockChangeType;
import com.example.arkaproductapplication.domain.model.Product;
import com.example.arkaproductapplication.domain.port.in.ProductUseCase;
import com.example.arkaproductapplication.domain.port.out.ProductRepositoryPort;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCase {

    private static final int MIN_STOCK = 1;

    private final ProductRepositoryPort productRepositoryPort;
    private final StockAuditService stockAuditService;

    @Override
    @Transactional
    public ServiceResult<Product> createProduct(Product product) {
        if (product == null) return ServiceResult.failure("El producto no puede ser nulo");
        if (product.getName() == null || product.getName().isBlank()) return ServiceResult.failure("El nombre del producto es obligatorio");
        if (product.getPrice() == null) return ServiceResult.failure("El precio del producto es obligatorio");
        if (product.getPrice().signum() < 0) return ServiceResult.failure("El precio no puede ser negativo");

        Integer initial = product.getStock();
        if (initial != null) {
            if (initial < 0) return ServiceResult.failure("El stock inicial no puede ser negativo");
            if (initial == 0) return ServiceResult.failure("El stock inicial no puede ser 0");
        } else {
            product.setStock(MIN_STOCK);
        }

        if (product.getProductStatus() == null) product.setProductStatus(ProductStatus.ACTIVE);

        Product saved = productRepositoryPort.save(product);
        return ServiceResult.success(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceResult<List<Product>> getAllProducts() {
        List<Product> list = productRepositoryPort.findAll().stream()
                .filter(p -> p.getProductStatus() == null || p.getProductStatus() == ProductStatus.ACTIVE)
                .toList();
        return ServiceResult.success(list);
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceResult<Optional<Product>> getProductById(Long id) {
        Optional<Product> opt = productRepositoryPort.findById(id)
                .filter(p -> p.getProductStatus() == null || p.getProductStatus() == ProductStatus.ACTIVE);
        if (opt.isEmpty()) return ServiceResult.failure("Producto no encontrado");
        return ServiceResult.success(opt);
    }

    @Override
    @Transactional
    public ServiceResult<Product> updateProduct(Long productId, Product incoming) {
        if (incoming == null) return ServiceResult.failure("Datos inválidos");
        Optional<Product> optional = productRepositoryPort.findById(productId);
        if (optional.isEmpty()) return ServiceResult.failure("Producto no encontrado");

        Product existing = optional.get();

        if (incoming.getName() != null && incoming.getName().isBlank()) return ServiceResult.failure("El nombre no puede ser vacío");
        if (incoming.getPrice() != null && incoming.getPrice().signum() < 0) return ServiceResult.failure("El precio no puede ser negativo");
        if (incoming.getStock() != null) {
            if (incoming.getStock() < 0) return ServiceResult.failure("El stock no puede ser negativo");
            if (incoming.getStock() == 0) return ServiceResult.failure("El stock no puede ser 0");
        }

        Integer oldStock = existing.getStock();
        Integer newStock = incoming.getStock();

        if (incoming.getName() != null) existing.setName(incoming.getName());
        if (incoming.getDescription() != null) existing.setDescription(incoming.getDescription());
        if (incoming.getPrice() != null) existing.setPrice(incoming.getPrice());
        if (incoming.getBrand() != null) existing.setBrand(incoming.getBrand());
        if (incoming.getCategory() != null) existing.setCategory(incoming.getCategory());
        if (incoming.getProductStatus() != null) existing.setProductStatus(incoming.getProductStatus());
        if (newStock != null) existing.setStock(newStock);

        Product saved = productRepositoryPort.save(existing);

        if (newStock != null && oldStock != null && !oldStock.equals(newStock)) {
            int delta = newStock - oldStock;
            StockChangeType type = delta >= 0 ? StockChangeType.INCREMENT : StockChangeType.DECREMENT;
            stockAuditService.recordChange(productId, oldStock, newStock, delta, type, "MANUAL_UPDATE");
        }
        return ServiceResult.success(saved);
    }

    @Override
    @Transactional
    public ServiceResult<Void> deleteProductById(Long id) {
        Optional<Product> optional = productRepositoryPort.findById(id);
        if (optional.isEmpty()) return ServiceResult.failure("Producto no encontrado");
        Product existing = optional.get();
        existing.setProductStatus(ProductStatus.INACTIVE);
        productRepositoryPort.save(existing);
        return ServiceResult.success(null);
    }

    @Override
    @Transactional
    public ServiceResult<Void> decrementStock(Long productId, int quantity) {
        return decrementStock(productId, quantity, "ORDER_UPDATE");
    }

    @Override
    @Transactional
    public ServiceResult<Void> incrementStock(Long productId, int quantity) {
        return incrementStock(productId, quantity, "ORDER_CANCELLED");
    }

    @Transactional
    public ServiceResult<Void> incrementStock(Long productId, int quantity, String reason) {
        if (quantity <= 0) return ServiceResult.failure("La cantidad debe ser mayor a 0");

        Optional<Product> optional = productRepositoryPort.findById(productId);
        if (optional.isEmpty()) return ServiceResult.failure("Producto no encontrado");

        Product product = optional.get();
        int oldStock = Optional.ofNullable(product.getStock()).orElse(MIN_STOCK);
        int newStock = oldStock + quantity;

        product.setStock(newStock);
        productRepositoryPort.save(product);

        String r = (reason != null && !reason.isBlank()) ? reason : "ORDER_CANCELLED";
        stockAuditService.recordChange(productId, oldStock, newStock, quantity, StockChangeType.INCREMENT, r);
        return ServiceResult.success(null);
    }

    @Transactional
    public ServiceResult<Void> decrementStock(Long productId, int quantity, String reason) {
        if (quantity <= 0) return ServiceResult.failure("La cantidad debe ser mayor a 0");

        Optional<Product> optional = productRepositoryPort.findById(productId);
        if (optional.isEmpty()) return ServiceResult.failure("Producto no encontrado");

        Product product = optional.get();
        int oldStock = Optional.ofNullable(product.getStock()).orElse(MIN_STOCK);

        if (oldStock < quantity) return ServiceResult.failure("Stock insuficiente");
        int newStock = oldStock - quantity;

        if (newStock == 0) {
            return ServiceResult.failure(
                "No se puede realizar esta operación, el producto quedaría agotado. Por favor, revise el inventario o ajuste la cantidad."
            );
        }

        product.setStock(newStock);
        productRepositoryPort.save(product);

        String r = (reason != null && !reason.isBlank()) ? reason : "ORDER_UPDATE";
        stockAuditService.recordChange(productId, oldStock, newStock, -quantity, StockChangeType.DECREMENT, r);
        return ServiceResult.success(null);
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceResult<Boolean> isAvailable(Long productId, int quantity) {
        if (quantity <= 0) return ServiceResult.success(false);
        boolean available = productRepositoryPort.findById(productId)
                .map(p -> {
                    int stock = Optional.ofNullable(p.getStock()).orElse(MIN_STOCK);
                    return stock >= quantity && (stock - quantity) >= MIN_STOCK;
                })
                .orElse(false);
        return ServiceResult.success(available);
    }

    @Override
    public Optional<BigDecimal> getPrice(Long id) {
        return productRepositoryPort.findById(id)
                .map(Product::getPrice);
    }
}
