package com.inventory.controller;

import com.inventory.entity.Product;
import com.inventory.service.ProductService;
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
    public List<Product> findAll() {
        return productService.findAll();
    }

    @GetMapping("/{id}")
    public Product findById(@PathVariable Long id){
        return productService.findById(id);
    }

    @PostMapping
    public Product create(@RequestBody Product product){
        return productService.create(product);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id,
                          @RequestBody Product product){
        return productService.update(id, product);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        productService.delete(id);
    }

    @GetMapping("/search")
    public List<Product> findByName(@RequestParam String name){
        return productService.findByName(name);
    }

    @GetMapping("/out-of-stock")
    public List<Product> findOutOfStock(){
        return productService.findOutOfStock();
    }

    @GetMapping("/price")
    public List<Product> findByPriceGreaterThan(@RequestParam BigDecimal minPrice){
        return productService.findByPriceGreaterThan(minPrice);
    }

    @GetMapping("/stock-value")
    public BigDecimal calculateTotalStockValue(){
        return productService.calculateTotalStockValue();
    }

    @PatchMapping("/{id}/add-stock")
    public Product addStock(@PathVariable Long id,
                            @RequestParam Integer quantity){
        return productService.addStock(id, quantity);
    }

    @PatchMapping("/{id}/remove-stock")
    public Product removeStock(@PathVariable Long id,
                               @RequestParam Integer quantity){
        return productService.removeStock(id, quantity);
    }


}
