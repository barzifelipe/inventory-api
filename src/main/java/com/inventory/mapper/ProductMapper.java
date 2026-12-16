package com.inventory.mapper;

import com.inventory.dto.ProductRequestDTO;
import com.inventory.dto.ProductResponseDTO;
import com.inventory.entity.Product;

public class ProductMapper {
    public static Product toEntity(ProductRequestDTO dto){
        return new Product(
            dto.name(),
            dto.description(),
            dto.price(),
            dto.quantity()
        );
    }

    public static ProductResponseDTO toDTO(Product product){
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
