package com.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponseDTO(
    Long id,
    String name,
    String description,
    BigDecimal price,
    Integer quantity,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
