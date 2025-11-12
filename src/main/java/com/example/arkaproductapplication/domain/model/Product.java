package com.example.arkaproductapplication.domain.model;

import java.math.BigDecimal;

import com.example.arkaproductapplication.domain.enums.ProductStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@EqualsAndHashCode(of = "id")
public class Product {

    private Long id;
    private String name;
    private Category category;
    private Brand brand;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private ProductStatus productStatus;
    private String createdBy;
}
