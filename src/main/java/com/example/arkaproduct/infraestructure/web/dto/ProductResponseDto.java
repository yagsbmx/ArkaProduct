package com.example.arkaproduct.infraestructure.web.dto;

import com.example.arkaproduct.domain.enums.ProductStatus;
import java.math.BigDecimal;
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
}

