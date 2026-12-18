package com.inventory.service;

import com.inventory.entity.Product;
import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldFindProductById() {
        Product product = new Product(
                "Monitor",
                "Monitor 24 polegadas",
                new BigDecimal("899.90"),
                10
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product result = productService.findById(1L);

        assertEquals(product, result);
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound(){
        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.findById(1L)
        );
    }

    @Test
    void shouldAddStock(){
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product result = productService.addStock(1L, 5);

        assertEquals(15, result.getQuantity());
    }

    @Test
    void shouldRemoveStock(){
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product result = productService.removeStock(1L, 3);

        assertEquals(7, result.getQuantity());
    }

    @Test
    void shouldThrowExceptionWhenStockIsInsufficient(){
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                InsufficientStockException.class,
                () -> productService.removeStock(1L, 15)
        );

        assertEquals(10, product.getQuantity());
    }

    @Test
    void shouldThrowExceptionWhenStockQuantityIsInvalid() {
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.addStock(1L, -5)
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldCreateProduct() {
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        when(productRepository.save(product))
                .thenReturn(product);

        Product result = productService.create(product);

        assertEquals(product, result);

        verify(productRepository).save(product);
    }

    @Test
    void shouldUpdateProduct() {
        Product product1 = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        Product product2 = new Product(
                "Monitor",
                "Monitor 24 polegadas",
                new BigDecimal("899.90"),
                20
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product1));

        Product result = productService.update(1L, product2);

        assertEquals(product2.getName(), result.getName());
        assertEquals(product2.getDescription(), result.getDescription());
        assertEquals(product2.getPrice(), result.getPrice());
        assertEquals(product2.getQuantity(), result.getQuantity());
    }

    @Test
    void shouldDeleteProduct() {
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.delete(1L);

        verify(productRepository).delete(product);
    }

    @Test
    void shouldFindAllProducts() {
        Product product1 = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        Product product2 = new Product(
                "Monitor",
                "Monitor 24 polegadas",
                new BigDecimal("899.90"),
                20
        );

        List<Product> products = List.of(product1, product2);

        when(productRepository.findAll())
                .thenReturn(products);

        List<Product> result = productService.findAll();

        assertEquals(products, result);

        verify(productRepository).findAll();
    }

    @Test
    void shouldFindProductsByName() {
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        List<Product> products = List.of(product);

        when(productRepository.findByNameContainingIgnoreCase("Teclado"))
                .thenReturn(products);

       List<Product> result = productService.findByName("Teclado");

       assertEquals(products, result);

       verify(productRepository).findByNameContainingIgnoreCase("Teclado");
    }

    @Test
    void shouldFindProductByPriceGreaterThan() {
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        List<Product> products = List.of(product);

        when(productRepository.findByPriceGreaterThan(new BigDecimal("100.00")))
                .thenReturn(products);

        List<Product> result = productService.findByPriceGreaterThan(new BigDecimal("100.00"));

        assertEquals(products, result);

        verify(productRepository).findByPriceGreaterThan(new BigDecimal("100.00"));
    }

    @Test
    void shouldFindOutOfStockProducts() {
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                0
        );

        List<Product> products = List.of(product);

        when(productRepository.findByQuantity(0))
                .thenReturn(products);

        List<Product> result = productService.findOutOfStock();

        assertEquals(products, result);

        verify(productRepository).findByQuantity(0);
    }

    @Test
    void shouldCalculateTotalStockValue(){
        when(productRepository.calculateTotalStockValue())
                .thenReturn(new BigDecimal("1500.00"));

        BigDecimal result = productService.calculateTotalStockValue();

        assertEquals(new BigDecimal("1500.00"), result);

        verify(productRepository).calculateTotalStockValue();
    }
}
