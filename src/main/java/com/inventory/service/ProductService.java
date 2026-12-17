package com.inventory.service;

import com.inventory.entity.Product;
import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.channels.IllegalChannelGroupException;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    @Transactional
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product findById(Long id){
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Produto não encotrado ID: "+ id));
    }

    @Transactional
    public Product create(Product product){
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, Product product){
        Product existingProduct = findById(id);

        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setQuantity(product.getQuantity());

        return existingProduct;
    }

    @Transactional
    public void delete(Long id){
        Product existingProduct = findById(id);
        productRepository.delete(existingProduct);
    }

    @Transactional(readOnly = true)
    public List<Product> findByName(String name){
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional(readOnly = true)
    public List<Product> findOutOfStock(){
        return productRepository.findByQuantity(0);
    }

    @Transactional(readOnly = true)
    public List<Product> findByPriceGreaterThan(BigDecimal price){
        return productRepository.findByPriceGreaterThan(price);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateTotalStockValue(){
        return productRepository.calculateTotalStockValue();
    }

    @Transactional
    public Product addStock(Long id, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantidade inválida");
        }

        Product product = findById(id);

        product.setQuantity(product.getQuantity() + quantity);

        return product;
    }

    @Transactional
    public Product removeStock(Long id, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantidade inválida");
        }

        Product product = findById(id);

        if(product.getQuantity() < quantity){
            throw new InsufficientStockException("Estoque insuficiente");
        }

        product.setQuantity(product.getQuantity() - quantity);

        return product;
    }
}
