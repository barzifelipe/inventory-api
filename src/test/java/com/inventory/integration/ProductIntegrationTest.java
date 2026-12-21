package com.inventory.integration;

import com.inventory.entity.Product;
import com.inventory.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create")
@Testcontainers
@AutoConfigureMockMvc
public class ProductIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17")
                    .withDatabaseName("inventory_test");

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM products");
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldConnectToDatabase() {
        String database = jdbcTemplate.queryForObject(
                "SELECT current_database()", String.class
        );

        assertEquals("inventory_test", database);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateProduct() throws Exception {
        String json = """
            {
                "name": "Teclado",
                "description": "Teclado mecanico",
                "price": 150.00,
                "quantity": 10
            }
            """;

        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Teclado"))
                .andExpect(jsonPath("$.quantity").value(10));

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM products WHERE name = ?",
                Integer.class,
                "Teclado"
        );

        assertEquals(1, count);
    }

    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldFindProductById() throws Exception {
        Product product = productRepository.save(
                new Product(
                        "Teclado",
                        "Teclado Gamer",
                        new BigDecimal("149.90"),
                        10
                )
        );

        mockMvc.perform(get("/products/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(product.getId()))
                .andExpect(jsonPath("$.name").value("Teclado"));
    }

    @Test
    void shouldUpdateProduct() throws Exception {
        Product product = productRepository.save(
                new Product(
                        "Teclado",
                        "Teclado Gamer",
                        new BigDecimal("149.90"),
                        10
                )
        );

        String json = """
               {
                    "name": "Teclado Mecanico",
                    "description": "Teclado RGB",
                    "price": 199.90,
                    "quantity": 15
               }
               """;

        mockMvc.perform(put("/products/{id}", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Teclado Mecanico"))
                .andExpect(jsonPath("$.description").value("Teclado RGB"))
                .andExpect(jsonPath("$.price").value(199.90))
                .andExpect(jsonPath("$.quantity").value(15));

        Product updateProduct = productRepository
                .findById(product.getId())
                .orElseThrow();

        assertEquals("Teclado Mecanico", updateProduct.getName());
        assertEquals("Teclado RGB", updateProduct.getDescription());
        assertEquals(new BigDecimal("199.90"), updateProduct.getPrice());
        assertEquals(15, updateProduct.getQuantity());
    }

    @Test
    void shouldDeleteProduct() throws Exception{
        Product product = productRepository.save(
                new Product(
                        "Teclado",
                        "Teclado Gamer",
                        new BigDecimal("149.90"),
                        10
                )
        );

        mockMvc.perform(delete("/products/{id}", product.getId()))
                .andExpect(status().isNoContent());

        boolean productExists = productRepository.existsById(product.getId());

        assertFalse(productExists);
    }

    @Test
    void shouldAddStock() throws Exception {
        Product product = productRepository.save(
            new Product(
                    "Teclado",
                    "Teclado Gamer",
                    new BigDecimal("149.90"),
                    10
            )
        );



        mockMvc.perform(patch("/products/{id}/add-stock", product.getId())
                .param("quantity", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(15));

        Product updateProduct = productRepository
                .findById(product.getId())
                .orElseThrow();

        assertEquals(15, updateProduct.getQuantity());
    }
}
