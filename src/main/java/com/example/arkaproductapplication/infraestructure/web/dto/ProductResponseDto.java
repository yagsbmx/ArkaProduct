package com.example.arkaproductapplication.infraestructure.web.dto;

import java.math.BigDecimal;

import com.example.arkaproductapplication.domain.enums.ProductStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponseDto {

    private Long id;
    private String name;
    private String categoryName;
    private String brandName;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private ProductStatus productStatus;
    private String createdBy;
}

