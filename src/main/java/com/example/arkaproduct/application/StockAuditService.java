package com.example.arkaproduct.application;

import com.example.arkaproduct.domain.enums.StockChangeType;
import com.example.arkaproduct.infraestructure.persistence.entity.ProductEntity;
import com.example.arkaproduct.infraestructure.persistence.entity.StockMovementEntity;
import com.example.arkaproduct.infraestructure.persistence.repository.ProductJpaRepository;
import com.example.arkaproduct.infraestructure.persistence.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StockAuditService {

    private final ProductJpaRepository productRepo;
    private final StockMovementRepository movementRepo;

    @Transactional
    public void recordChange(Long productId,
                             int oldStock,
                             int newStock,
                             int delta,
                             StockChangeType type,
                             String reason) {
        ProductEntity p = productRepo.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "product not found"));

        StockMovementEntity.Type movementType =
                (type == StockChangeType.INCREMENT) ? StockMovementEntity.Type.INCREMENT : StockMovementEntity.Type.DECREMENT;

        StockMovementEntity m = new StockMovementEntity();
        m.setProduct(p);
        m.setType(movementType);
        m.setQuantity(Math.abs(delta));
        m.setPreviousStock(oldStock);
        m.setNewStock(newStock);
        m.setReason(reason);
        movementRepo.save(m);

        p.setStock(newStock);
        productRepo.save(p);
    }

    @Transactional
    public ProductEntity applyIncrement(ProductEntity p, int qty, String reason) {
        int previous = p.getStock() == null ? 0 : p.getStock();
        int updated = previous + qty;

        StockMovementEntity m = new StockMovementEntity();
        m.setProduct(p);
        m.setType(StockMovementEntity.Type.INCREMENT);
        m.setQuantity(qty);
        m.setPreviousStock(previous);
        m.setNewStock(updated);
        m.setReason(reason);
        movementRepo.save(m);

        p.setStock(updated);
        return productRepo.save(p);
    }

    @Transactional
    public ProductEntity applyDecrement(ProductEntity p, int qty, String reason) {
        int previous = p.getStock() == null ? 0 : p.getStock();
        if (previous < qty) throw new ResponseStatusException(HttpStatus.CONFLICT, "insufficient stock");
        int updated = previous - qty;

        StockMovementEntity m = new StockMovementEntity();
        m.setProduct(p);
        m.setType(StockMovementEntity.Type.DECREMENT);
        m.setQuantity(qty);
        m.setPreviousStock(previous);
        m.setNewStock(updated);
        m.setReason(reason);
        movementRepo.save(m);

        p.setStock(updated);
        return productRepo.save(p);
    }
}
