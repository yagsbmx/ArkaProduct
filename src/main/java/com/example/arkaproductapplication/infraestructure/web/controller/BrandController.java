package com.example.arkaproductapplication.infraestructure.web.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.arkaproductapplication.domain.model.Brand;
import com.example.arkaproductapplication.domain.port.in.IBrandUseCase;
import com.example.arkaproductapplication.infraestructure.web.dto.BrandRequestDto;
import com.example.arkaproductapplication.infraestructure.web.dto.BrandResponseDto;
import com.example.arkaproductapplication.infraestructure.web.mapper.BrandDtoMapper;

@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
public class BrandController {

    private final IBrandUseCase useCase;
    private final BrandDtoMapper mapper;

    @PostMapping("/create")
    public ResponseEntity<BrandResponseDto> createBrand(@Valid @RequestBody BrandRequestDto brandRequestDto) {
        Brand brand = mapper.requestToDomain(brandRequestDto);
        Brand saved = useCase.createBrand(brand);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.domainToResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BrandResponseDto> getBrandById(@PathVariable("id") Long id) {
        Optional<Brand> maybeBrand = useCase.getBrandById(id);
        return maybeBrand
                .map(brand -> ResponseEntity.ok(mapper.domainToResponse(brand)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));
    }

    @GetMapping
    public ResponseEntity<List<BrandResponseDto>> getAllBrands() {
        List<Brand> brands = useCase.getAllBrands();
        List<BrandResponseDto> responseDtos = brands.stream()
                .map(mapper::domainToResponse)
                .toList();
        return ResponseEntity.ok(responseDtos);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<BrandResponseDto> updateBrandById(@PathVariable("id") Long id,
                                                            @Valid @RequestBody BrandRequestDto brandRequestDto) {
        Brand brand = mapper.requestToDomain(brandRequestDto);
        Brand updated = useCase.updateBrandById(id, brand);
        return ResponseEntity.ok(mapper.domainToResponse(updated));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteBrandById(@PathVariable("id") Long id) {
        useCase.deleteBrandById(id);
        return ResponseEntity.noContent().build();
    }
}
