package com.inventory.controller;

import com.inventory.entity.Product;
import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void shouldFindAllProducts() throws Exception{
        when(productService.findAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void shouldFindProductById() throws Exception{
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        when(productService.findById(1L))
                .thenReturn(product);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Teclado"))
                .andExpect(jsonPath("$.quantity").value(10));
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception{
        when(productService.findById(1L))
                .thenThrow(new ProductNotFoundException("Produto não encontrado"));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Produto não encontrado"));
    }

    @Test
    void shouldCreateProduct() throws Exception {
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        String json = """
    {
        "name": "Teclado",
        "description": "Teclado Gamer",
        "price": 149.90,
        "quantity": 10
    }
    """;

        when(productService.create(any(Product.class)))
                .thenReturn(product);

        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Teclado"))
                .andExpect(jsonPath("$.description").value("Teclado Gamer"))
                .andExpect(jsonPath("$.price").value(149.90))
                .andExpect(jsonPath("$.quantity").value(10));


    }

    @Test
    void shouldReturnBadRequestWhenProductIsInvalid() throws Exception {
        String json = """
    {
        "name": "Teclado",
        "description": "Teclado Gamer",
        "price": -149.90,
        "quantity": 10
    }
    """;

        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void shouldUpdateProduct() throws Exception {
        Product product = new Product(
                "Monitor",
                "Monitor 24 polegadas",
                new BigDecimal("899.90"),
                15
        );

        String json = """
    {
        "name": "Monitor",
        "description": "Monitor 24 polegadas",
        "price": 899.90,
        "quantity": 15
    }
    """;

        when(productService.update(eq(1L), any(Product.class)))
                .thenReturn(product);

        mockMvc.perform(put("/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Monitor"))
                .andExpect(jsonPath("$.description").value("Monitor 24 polegadas"))
                .andExpect(jsonPath("$.price").value(899.90))
                .andExpect(jsonPath("$.quantity").value(15));
    }

    @Test
    void shouldDeleteProduct() throws Exception {
        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isNoContent());

        verify(productService).delete(1L);
    }

    @Test
    void shouldFindProductsByName() throws Exception {
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        when(productService.findByName("Teclado"))
                .thenReturn(List.of(product));

        mockMvc.perform(get("/products/search?name=Teclado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Teclado"));
    }

    @Test
    void shouldFindProductsByPriceGreaterThan() throws Exception {
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                10
        );

        when(productService.findByPriceGreaterThan(new BigDecimal("100.00")))
                .thenReturn(List.of(product));

        mockMvc.perform(get("/products/price?minPrice=100.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].price").value(149.90));
    }

    @Test
    void shouldFindOutOfStockProducts() throws Exception {
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                0
        );

        when(productService.findOutOfStock())
                .thenReturn(List.of(product));

        mockMvc.perform(get("/products/out-of-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].quantity").value(0));
    }

    @Test
    void shouldCalculateTotalStockValue() throws Exception {
        when(productService.calculateTotalStockValue())
                .thenReturn(new BigDecimal("1500.00"));

        mockMvc.perform(get("/products/stock-value"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(1500.00));
    }

    @Test
    void shouldAddStock() throws Exception {
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                15
        );

        when(productService.addStock(1L, 5))
                .thenReturn(product);

        mockMvc.perform(patch("/products/1/add-stock?quantity=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(15));
    }

    @Test
    void shouldRemoveStock() throws Exception {
        Product product = new Product(
                "Teclado",
                "Teclado Gamer",
                new BigDecimal("149.90"),
                7
        );

        when(productService.removeStock(1L, 3))
                .thenReturn(product);

        mockMvc.perform(patch("/products/1/remove-stock?quantity=3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(7));
    }

    @Test
    void shouldReturnConflictWhenStockIsInsufficient() throws Exception {
        when(productService.removeStock(1L, 15))
                .thenThrow(new InsufficientStockException("Estoque insuficiente"));

        mockMvc.perform(patch("/products/1/remove-stock?quantity=15"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Estoque insuficiente"));
    }
}
