package com.inventory.repository;

import com.inventory.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByQuantity(Integer quantity);
    List<Product> findByPriceGreaterThan(BigDecimal price);

    @Query("SELECT COALLESCE(SUM (p.price*p.quantity),0) FROM Product p")
    BigDecimal calculateTotalStockValue();


    //@Query("SELECT p FROM Product p WHERE p.quantity < :quantity")
    //List<Product> findLowStockProducts(
    //    @Param("quantity") Integer quantity
    //);
}
