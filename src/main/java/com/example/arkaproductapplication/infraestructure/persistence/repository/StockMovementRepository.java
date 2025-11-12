package com.example.arkaproductapplication.infraestructure.persistence.repository;

import com.example.arkaproductapplication.infraestructure.persistence.entity.StockMovementEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovementEntity, Long> {

    Page<StockMovementEntity> findByProductId(Long productId, Pageable pageable);

    @Query("""
        SELECT m FROM StockMovementEntity m
        JOIN FETCH m.product p
        JOIN FETCH p.brand b
        JOIN FETCH p.category c
        WHERE m.createdAt BETWEEN :start AND :end
        ORDER BY p.id ASC, m.createdAt ASC
    """)
    List<StockMovementEntity> findAllBetween(@Param("start") LocalDateTime start,
                                             @Param("end") LocalDateTime end);
}
