package com.example.arkaproduct.infraestructure.web.controller;

import com.example.arkaproduct.application.service.LowStockReportService;
import com.example.arkaproduct.config.InventoryProperties;
import com.example.arkaproduct.domain.model.Product;
import com.example.arkaproduct.domain.port.in.ProductUseCase;
import com.example.arkaproduct.infraestructure.persistence.repository.ProductJpaRepository;
import com.example.arkaproduct.infraestructure.persistence.repository.StockMovementRepository;
import com.example.arkaproduct.infraestructure.web.dto.ProductRequestDto;
import com.example.arkaproduct.infraestructure.web.dto.ProductResponseDto;
import com.example.arkaproduct.infraestructure.web.dto.StockMovementResponseDto;
import com.example.arkaproduct.infraestructure.web.mapper.ProductDtoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.nio.file.Files;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductUseCase useCase;
    private final ProductDtoMapper mapper;
    private final LowStockReportService lowStockReportService;
    private final InventoryProperties props;
    private final StockMovementRepository movementRepo;
    private final ProductJpaRepository productRepo;

    @PostMapping("/create")
    public ResponseEntity<ProductResponseDto> createProduct(@Valid @RequestBody ProductRequestDto productRequestDto) {
        Product product = mapper.requestToDomain(productRequestDto);
        Product saved = useCase.createProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.domainToResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getProductById(@PathVariable("id") Long id) {
        Optional<Product> maybe = useCase.getProductById(id);
        return maybe
                .map(p -> ResponseEntity.ok(mapper.domainToResponse(p)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDto>> getAllProducts() {
        List<Product> products = useCase.getAllProducts();
        List<ProductResponseDto> dtos = products.stream().map(mapper::domainToResponse).toList();
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ProductResponseDto> updateProductById(@PathVariable("id") Long id,
                                                                @Valid @RequestBody ProductRequestDto productRequestDto) {
        Product toUpdate = mapper.requestToDomain(productRequestDto);
        Product updated = useCase.updateProduct(id, toUpdate);
        return ResponseEntity.ok(mapper.domainToResponse(updated));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteProductById(@PathVariable("id") Long id) {
        useCase.deleteProductById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/available")
    public ResponseEntity<Boolean> isAvailable(@PathVariable("id") Long id,
                                               @RequestParam("quantity") int quantity) {
        return ResponseEntity.ok(useCase.isAvailable(id, quantity));
    }

    @PutMapping("/update/stock/{id}/increment")
    public ResponseEntity<Void> incrementStock(@PathVariable("id") Long id,
                                               @RequestParam("quantity") int quantity) {
        useCase.incrementStock(id, quantity);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/update/stock/{id}/decrement")
    public ResponseEntity<Void> decrementStock(@PathVariable("id") Long id,
                                               @RequestParam("quantity") int quantity) {
        useCase.decrementStock(id, quantity);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/stock-movements")
    public ResponseEntity<?> listMovements(@PathVariable("id") Long id,
                                           @RequestParam(name = "page", defaultValue = "0") int page,
                                           @RequestParam(name = "size", defaultValue = "20") int size) {
        var product = productRepo.findById(id).orElseThrow();
        var pageRes = movementRepo.findByProduct(product, PageRequest.of(page, size))
                .map(m -> new StockMovementResponseDto(
                        m.getId(),
                        product.getId(),
                        m.getType().name(),
                        m.getQuantity(),
                        m.getPreviousStock(),
                        m.getNewStock(),
                        m.getReason(),
                        m.getCreatedAt()
                ));
        return ResponseEntity.ok(pageRes);
    }

    @GetMapping("/reports/low-stock/csv")
    public ResponseEntity<FileSystemResource> getLowStockCsv(
            @RequestParam(name = "force", defaultValue = "false") boolean force) throws Exception {

        ensureReportsDir();
        File latest = force ? null : latestFile("csv");
        if (latest == null || isStale(latest)) {
            latest = lowStockReportService.generateCsv(LocalDate.now());
        }
        return serve(latest, "text/csv");
    }

    @GetMapping("/reports/low-stock/pdf")
    public ResponseEntity<FileSystemResource> getLowStockPdf(
            @RequestParam(name = "force", defaultValue = "false") boolean force) throws Exception {

        ensureReportsDir();
        File latest = force ? null : latestFile("pdf");
        if (latest == null || isStale(latest)) {
            latest = lowStockReportService.generatePdf(LocalDate.now());
        }
        return serve(latest, "application/pdf");
    }


    private void ensureReportsDir() throws Exception {
        File dir = new File(props.getReportsDir());
        if (!dir.exists()) {
            Files.createDirectories(dir.toPath());
        }
    }

    private File latestFile(String ext) throws Exception {
        File dir = new File(props.getReportsDir());
        if (!dir.exists()) return null;
        return Files.list(dir.toPath())
                .filter(p -> p.getFileName().toString().endsWith("." + ext))
                .map(java.nio.file.Path::toFile)
                .max(Comparator.comparingLong(File::lastModified))
                .orElse(null);
    }

    private boolean isStale(File f) {
        LocalDate fileDay = Instant.ofEpochMilli(f.lastModified())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        return !LocalDate.now().equals(fileDay);
    }

    private ResponseEntity<FileSystemResource> serve(File f, String contentType) {
        FileSystemResource res = new FileSystemResource(f);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + f.getName())
                .body(res);
    }
}
