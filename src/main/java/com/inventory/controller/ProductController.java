package com.inventory.controller;

import com.inventory.dto.ProductRequestDTO;
import com.inventory.dto.ProductResponseDTO;
import com.inventory.entity.Product;
import com.inventory.mapper.ProductMapper;
import com.inventory.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController (ProductService productService){
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "List all products")
    public ResponseEntity<List<ProductResponseDTO>> findAll() {
        List<Product> products = productService.findAll();

        List<ProductResponseDTO> response = products.stream()
                .map(ProductMapper::toDTO)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find a product by ID")
    public ResponseEntity<ProductResponseDTO> findById(@PathVariable Long id){
        Product product = productService.findById(id);

        ProductResponseDTO response = ProductMapper.toDTO(product);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Create a new product")
    public ResponseEntity<ProductResponseDTO> create(@Valid @RequestBody ProductRequestDTO dto){
        Product product = ProductMapper.toEntity(dto);

        Product productSaved = productService.create(product);

        ProductResponseDTO response = ProductMapper.toDTO(productSaved);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    public ResponseEntity<ProductResponseDTO> update(@PathVariable Long id,
                          @Valid @RequestBody ProductRequestDTO dto){
        Product product = ProductMapper.toEntity(dto);

        Product updatedProduct = productService.update(id, product);

        ProductResponseDTO response = ProductMapper.toDTO(updatedProduct);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search products by name")
    public ResponseEntity<List<ProductResponseDTO>> findByName(@RequestParam String name){
        List<Product> products = productService.findByName(name);

        List<ProductResponseDTO> response = products.stream()
                .map(ProductMapper::toDTO)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/out-of-stock")
    @Operation(summary = "List out-of-stock products")
    public ResponseEntity<List<ProductResponseDTO>> findOutOfStock(){
        List<Product> products = productService.findOutOfStock();

        List<ProductResponseDTO> response = products.stream()
                .map(ProductMapper::toDTO)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/price")
    @Operation(summary = "Find products with price greater than the specified value")
    public ResponseEntity<List<ProductResponseDTO>> findByPriceGreaterThan(@RequestParam BigDecimal minPrice){
        List<Product> products = productService.findByPriceGreaterThan(minPrice);

        List<ProductResponseDTO> response = products.stream()
                .map(ProductMapper::toDTO)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/stock-value")
    @Operation(summary = "Calculate total stock value")
    public ResponseEntity<BigDecimal> calculateTotalStockValue(){
        return ResponseEntity.ok(productService.calculateTotalStockValue());
    }

    @PatchMapping("/{id}/add-stock")
    @Operation(summary = "Add stock to a product")
    public ResponseEntity<ProductResponseDTO> addStock(@Positive @PathVariable Long id,
                            @Positive @RequestParam Integer quantity){
        Product updatedProduct = productService.addStock(id, quantity);

        ProductResponseDTO response = ProductMapper.toDTO(updatedProduct);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/remove-stock")
    @Operation(summary = "Remove stock from a product")
    public ResponseEntity<ProductResponseDTO> removeStock(@Positive @PathVariable Long id,
                               @Positive @RequestParam Integer quantity){
        Product updatedProduct = productService.removeStock(id, quantity);

        ProductResponseDTO response = ProductMapper.toDTO(updatedProduct);

        return ResponseEntity.ok(response);
    }
}
