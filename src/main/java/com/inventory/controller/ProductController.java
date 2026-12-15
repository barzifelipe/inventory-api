package com.inventory.controller;

import com.inventory.entity.Product;
import com.inventory.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<List<Product>> findAll() {
        return ResponseEntity.ok(productService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> findById(@PathVariable Long id){
        return ResponseEntity.ok(productService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product product){

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.create(product));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id,
                          @RequestBody Product product){
        return ResponseEntity.ok(productService.update(id, product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> findByName(@RequestParam String name){
        return ResponseEntity.ok(productService.findByName(name));
    }

    @GetMapping("/out-of-stock")
    public ResponseEntity<List<Product>> findOutOfStock(){
        return ResponseEntity.ok(productService.findOutOfStock());
    }

    @GetMapping("/price")
    public ResponseEntity<List<Product>> findByPriceGreaterThan(@RequestParam BigDecimal minPrice){
        return ResponseEntity.ok(productService.findByPriceGreaterThan(minPrice));
    }

    @GetMapping("/stock-value")
    public ResponseEntity<BigDecimal> calculateTotalStockValue(){
        return ResponseEntity.ok(productService.calculateTotalStockValue());
    }

    @PatchMapping("/{id}/add-stock")
    public ResponseEntity<Product> addStock(@PathVariable Long id,
                            @RequestParam Integer quantity){
        return ResponseEntity.ok(productService.addStock(id, quantity));
    }

    @PatchMapping("/{id}/remove-stock")
    public ResponseEntity<Product> removeStock(@PathVariable Long id,
                               @RequestParam Integer quantity){
        return ResponseEntity.ok(productService.removeStock(id, quantity));
    }
}
