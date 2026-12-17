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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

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
}
