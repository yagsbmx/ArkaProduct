package com.example.arkaproductapplication.infraestructure.web.dto;


import java.time.LocalDateTime;

public record StockMovementResponseDto(
        Long id,
        Long productId,
        String type,
        Integer quantity,
        Integer previousStock,
        Integer newStock,
        String reason,
        LocalDateTime createdAt
) {}