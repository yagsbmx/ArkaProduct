package com.example.arkaproductapplication.infraestructure.web.controller;

import com.example.arkaproductapplication.application.common.ServiceResult;
import com.example.arkaproductapplication.application.service.LowStockReportService;
import com.example.arkaproductapplication.config.InventoryProperties;
import com.example.arkaproductapplication.domain.model.Product;
import com.example.arkaproductapplication.domain.port.in.ProductUseCase;
import com.example.arkaproductapplication.infraestructure.client.UserClient;
import com.example.arkaproductapplication.infraestructure.persistence.repository.ProductJpaRepository;
import com.example.arkaproductapplication.infraestructure.persistence.repository.StockMovementRepository;
import com.example.arkaproductapplication.infraestructure.web.dto.*;
import com.example.arkaproductapplication.infraestructure.web.mapper.ProductDtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Tag(name = "Productos", description = "Operaciones de gestión de productos e inventario")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductUseCase useCase;
    private final ProductDtoMapper mapper;
    private final LowStockReportService lowStockReportService;
    private final InventoryProperties props;
    private final StockMovementRepository movementRepo;
    private final ProductJpaRepository productRepo;
    private final UserClient userClient;

    @Operation(summary = "Crear producto", description = "Crea un nuevo producto en el sistema.")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<?> createProduct(@Valid @RequestBody ProductRequestDto dto, Authentication auth) {
        Product product = mapper.requestToDomain(dto);
        if (auth != null) product.setCreatedBy(auth.getName());
        ServiceResult<Product> result = useCase.createProduct(product);
        if (!result.success()) return ResponseEntity.badRequest().body(result);
        ProductResponseDto response = mapper.domainToResponse(result.data());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ServiceResult.success("Producto creado correctamente", response));
    }

    @Operation(summary = "Listar productos", description = "Obtiene todos los productos del sistema.")
    @GetMapping
    public ResponseEntity<?> getAllProducts() {
        ServiceResult<List<Product>> result = useCase.getAllProducts();
        if (!result.success()) return ResponseEntity.internalServerError().body(result);
        List<ProductResponseDto> dtos = result.data().stream().map(mapper::domainToResponse).toList();
        return ResponseEntity.ok(ServiceResult.success("Listado de productos", dtos));
    }

    @Operation(summary = "Obtener producto por ID", description = "Devuelve un producto según su identificador.")
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable("id") Long id) {
        ServiceResult<Optional<Product>> result = useCase.getProductById(id);
        if (!result.success())
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        if (result.data().isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ServiceResult.failure("Producto no encontrado"));
        ProductResponseDto dto = mapper.domainToResponse(result.data().get());
        return ResponseEntity.ok(ServiceResult.success("Producto encontrado", dto));
    }

    @Operation(summary = "Actualizar producto", description = "Actualiza los datos de un producto existente.")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateProductById(@PathVariable("id") Long id,
                                               @Valid @RequestBody ProductRequestDto dto) {
        Product toUpdate = mapper.requestToDomain(dto);
        ServiceResult<Product> result = useCase.updateProduct(id, toUpdate);
        if (!result.success() || result.data() == null) return ResponseEntity.badRequest().body(result);
        ProductResponseDto response = mapper.domainToResponse(result.data());
        return ResponseEntity.ok(ServiceResult.success("Producto actualizado correctamente", response));
    }

    @Operation(summary = "Eliminar producto", description = "Elimina un producto por su identificador.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProductById(@PathVariable("id") Long id) {
        ServiceResult<Void> result = useCase.deleteProductById(id);
        if (!result.success()) return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        return ResponseEntity.ok(ServiceResult.ok("Producto eliminado correctamente"));
    }

    @Operation(summary = "Verificar disponibilidad", description = "Verifica si un producto tiene stock suficiente.")
    @GetMapping(value = "/{id}/available", produces = "application/json")
    public Boolean isAvailable(@PathVariable("id") Long id,
                               @RequestParam(name = "quantity") Integer quantity) {
        return useCase.isAvailable(id, quantity).data();
    }

    @Operation(summary = "Obtener precio de un producto", description = "Retorna el precio actual del producto.")
    @GetMapping(value = "/{id}/price", produces = "application/json")
    public BigDecimal getPrice(@PathVariable("id") Long id) {
        return useCase.getPrice(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Precio no disponible"));
    }

    @PutMapping("/update/stock/{id}/increment")
    public ResponseEntity<?> incrementStock(@PathVariable("id") Long id,
                                            @RequestParam(name = "quantity") int quantity) {
        var r = useCase.incrementStock(id, quantity, "Aumento por compra");
        if (!r.success()) return ResponseEntity.badRequest().body(r);
        return ResponseEntity.ok(ServiceResult.ok("Stock incrementado correctamente"));
    }

    @PutMapping("/update/stock/{id}/decrement")
    public ResponseEntity<?> decrementStock(@PathVariable("id") Long id,
                                            @RequestParam(name = "quantity") int quantity) {
        var r = useCase.decrementStock(id, quantity, "Ajuste manual");
        if (!r.success()) return ResponseEntity.badRequest().body(r);
        return ResponseEntity.ok(ServiceResult.ok("Stock decrementado correctamente"));
    }

    @Operation(
        summary = "Listar movimientos de stock de un producto",
        description = "Devuelve los movimientos de stock registrados para un producto, con paginación.",
        parameters = {
            @Parameter(name = "id", description = "ID del producto", required = true),
            @Parameter(name = "page", description = "Número de página (por defecto 0)", example = "0"),
            @Parameter(name = "size", description = "Tamaño de página (por defecto 20)", example = "20")
        },
        responses = {
            @ApiResponse(responseCode = "200", description = "Movimientos encontrados",
                content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = StockMovementResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                content = @Content(mediaType = "application/json"))
        }
    )
    @GetMapping("/{id}/stock-movements")
    public ResponseEntity<?> listMovements(
            @PathVariable("id") Long id,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {

        if (!productRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }

        var pageRes = movementRepo.findByProductId(id, PageRequest.of(page, size))
                .map(m -> new StockMovementResponseDto(
                        m.getId(),
                        id,
                        m.getType().name(),
                        m.getQuantity(),
                        m.getPreviousStock(),
                        m.getNewStock(),
                        m.getReason(),
                        m.getCreatedAt()
                ));

        return ResponseEntity.ok(ServiceResult.success("Movimientos de stock listados correctamente", pageRes));
    }

    @Operation(summary = "Generar reporte CSV de bajo stock")
    @GetMapping("/reports/low-stock/csv")
    public ResponseEntity<?> getLowStockCsv(
            @RequestParam(name = "force", defaultValue = "false") boolean force) throws Exception {
        ensureReportsDir();
        File latest = force ? null : latestFile("csv");
        if (latest == null || isStale(latest))
            latest = lowStockReportService.generateCsv(LocalDate.now());
        if (latest == null || !latest.exists())
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ServiceResult.failure("No se encontró el reporte CSV"));
        return serve(latest, "text/csv");
    }

    @Operation(summary = "Generar reporte PDF de bajo stock")
    @GetMapping("/reports/low-stock/pdf")
    public ResponseEntity<?> getLowStockPdf(
            @RequestParam(name = "force", defaultValue = "false") boolean force) throws Exception {
        ensureReportsDir();
        File latest = force ? null : latestFile("pdf");
        if (latest == null || isStale(latest))
            latest = lowStockReportService.generatePdf(LocalDate.now());
        if (latest == null || !latest.exists())
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ServiceResult.failure("No se encontró el reporte PDF"));
        return serve(latest, "application/pdf");
    }

    @Operation(summary = "Obtener usuario desde user-service")
    @GetMapping("/user/{id}")
    public ResponseEntity<UserDto> getUserFromUserService(@PathVariable("id") Long id) {
        UserDto user = userClient.getUserById(id);
        return ResponseEntity.ok(user);
    }

    private void ensureReportsDir() throws Exception {
        File dir = new File(props.getReportsDir());
        if (!dir.exists()) Files.createDirectories(dir.toPath());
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
                .atZone(ZoneId.systemDefault()).toLocalDate();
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
