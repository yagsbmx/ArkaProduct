package com.example.arkaproductapplication.application;

import com.example.arkaproductapplication.domain.enums.StockChangeType;
import com.example.arkaproductapplication.infraestructure.persistence.entity.OutboxEventEntity;
import com.example.arkaproductapplication.infraestructure.persistence.entity.ProductEntity;
import com.example.arkaproductapplication.infraestructure.persistence.entity.StockMovementEntity;
import com.example.arkaproductapplication.infraestructure.persistence.repository.OutboxEventRepository;
import com.example.arkaproductapplication.infraestructure.persistence.repository.ProductJpaRepository;
import com.example.arkaproductapplication.infraestructure.persistence.repository.StockMovementRepository;
import com.example.arkaproductapplication.messaging.ProductEventPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockAuditService {

    private static final String MSG_STOCK_ZERO =
            "No se puede realizar esta operación, el producto quedaría agotado. Por favor, revise el inventario o ajuste la cantidad.";

    private final ProductJpaRepository productRepo;
    private final StockMovementRepository movementRepo;
    private final OutboxEventRepository outboxRepo;
    private final ObjectMapper objectMapper;
    private final ProductEventPublisher eventPublisher;

    @Transactional
    public void recordChange(Long productId,
                             int oldStock,
                             int newStock,
                             int delta,
                             StockChangeType type,
                             String reason) {

        ProductEntity product = productRepo.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "product not found"));

        if (type == StockChangeType.DECREMENT && newStock == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, MSG_STOCK_ZERO);
        }

        String normalizedReason = normalizeReason(type, reason);

        StockMovementEntity.Type movementType =
                (type == StockChangeType.INCREMENT)
                        ? StockMovementEntity.Type.INCREMENT
                        : StockMovementEntity.Type.DECREMENT;

        StockMovementEntity movement = new StockMovementEntity();
        movement.setProduct(product);
        movement.setType(movementType);
        movement.setQuantity(Math.abs(delta));
        movement.setPreviousStock(oldStock);
        movement.setNewStock(newStock);
        movement.setReason(normalizedReason);
        movementRepo.save(movement);

        product.setStock(newStock);
        productRepo.save(product);

        registerAndPublishEvent(product, oldStock, newStock, delta, type, normalizedReason);
    }

    @Transactional
    public ProductEntity applyIncrement(ProductEntity product, int qty, String reason) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                int previous = product.getStock() == null ? 0 : product.getStock();
                int updated = previous + qty;

                String normalizedReason = normalizeReason(StockChangeType.INCREMENT, reason);

                StockMovementEntity movement = new StockMovementEntity();
                movement.setProduct(product);
                movement.setType(StockMovementEntity.Type.INCREMENT);
                movement.setQuantity(qty);
                movement.setPreviousStock(previous);
                movement.setNewStock(updated);
                movement.setReason(normalizedReason);
                movementRepo.save(movement);

                product.setStock(updated);
                ProductEntity saved = productRepo.save(product);

                registerAndPublishEvent(saved, previous, updated, qty, StockChangeType.INCREMENT, normalizedReason);
                return saved;

            } catch (OptimisticLockException e) {
                handleOptimisticLock(e, product, attempt, "incrementar");
            }
        }
        return product;
    }

    @Transactional
    public ProductEntity applyDecrement(ProductEntity product, int qty, String reason) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                int previous = product.getStock() == null ? 0 : product.getStock();
                if (previous < qty)
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "insufficient stock");

                int updated = previous - qty;
                if (updated == 0) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, MSG_STOCK_ZERO);
                }

                String normalizedReason = normalizeReason(StockChangeType.DECREMENT, reason);

                StockMovementEntity movement = new StockMovementEntity();
                movement.setProduct(product);
                movement.setType(StockMovementEntity.Type.DECREMENT);
                movement.setQuantity(qty);
                movement.setPreviousStock(previous);
                movement.setNewStock(updated);
                movement.setReason(normalizedReason);
                movementRepo.save(movement);

                product.setStock(updated);
                ProductEntity saved = productRepo.save(product);

                registerAndPublishEvent(saved, previous, updated, -qty, StockChangeType.DECREMENT, normalizedReason);
                return saved;

            } catch (OptimisticLockException e) {
                handleOptimisticLock(e, product, attempt, "decrementar");
            }
        }
        return product;
    }

    private String normalizeReason(StockChangeType type, String reason) {
        String r = (reason == null) ? "" : reason.trim();
        if (type == StockChangeType.INCREMENT) {
            if (r.equalsIgnoreCase("ORDER_CANCELLED") || r.toLowerCase().contains("cancel")) {
                return "ORDER_CANCELLED";
            }
            if (r.isBlank() || r.equalsIgnoreCase("Ajuste manual")) {
                return "Ajuste manual";
            }
            return "Ajuste manual";
        } else {
            if (r.equalsIgnoreCase("Daño reportado") || r.toLowerCase().contains("daño") || r.toLowerCase().contains("damage")) {
                return "Daño reportado";
            }
            if (r.isBlank() || r.equalsIgnoreCase("Compra realizada") || r.toLowerCase().contains("compra")) {
                return "Compra realizada";
            }
            return "Compra realizada";
        }
    }

    private void registerAndPublishEvent(ProductEntity product,
                                         int oldStock,
                                         int newStock,
                                         int delta,
                                         StockChangeType type,
                                         String reason) {
        try {
            Map<String, Object> payloadMap = Map.of(
                    "productId", product.getId(),
                    "productName", product.getName(),
                    "oldStock", oldStock,
                    "newStock", newStock,
                    "delta", delta,
                    "type", type.name(),
                    "reason", reason,
                    "timestamp", Instant.now().toString()
            );

            String payload = objectMapper.writeValueAsString(payloadMap);

            OutboxEventEntity event = OutboxEventEntity.builder()
                    .aggregateType("Product")
                    .aggregateId(product.getId().toString())
                    .eventType("product.stock.changed")
                    .payload(payload)
                    .status(OutboxEventEntity.Status.PENDING)
                    .createdAt(Instant.now())
                    .build();

            outboxRepo.save(event);
            log.info("Evento Outbox registrado: product.stock.changed para producto {}", product.getId());

            eventPublisher.publishStockChanged(
                    product.getId(),
                    product.getName(),
                    oldStock,
                    newStock,
                    delta,
                    reason
            );

        } catch (Exception e) {
            log.error("Error al registrar o publicar evento Outbox para producto {}", product.getId(), e);
        }
    }

    private void handleOptimisticLock(OptimisticLockException e, ProductEntity product, int attempt, String action) {
        if (attempt == 2) {
            log.error("Error de concurrencia al {} stock de producto id={} después de 3 intentos", action, product.getId());
            throw e;
        }
        log.warn("Conflicto de concurrencia al {} stock de producto id={}, reintentando (intento {}/3)",
                action, product.getId(), attempt + 1);
        productRepo.findById(product.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "product not found"));
    }
}
