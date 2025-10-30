package com.example.arkaproduct.infraestructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryRequestDto {

    private Long id;
    @NotBlank(message = "El nombre no puede estar vacío")
    public String name;
}
