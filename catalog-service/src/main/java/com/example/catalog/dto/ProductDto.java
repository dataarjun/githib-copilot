package com.example.catalog.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductDto(
    Long id,
    @NotBlank(message = "Name is required") @Size(max = 200) String name,
    @NotBlank(message = "SKU is required")  @Size(max = 50)  String sku,
    @Size(max = 1000) String description,
    @NotNull @DecimalMin(value = "0.01", message = "Price must be > 0") BigDecimal price,
    @NotNull @Min(0) Integer stockQuantity,
    Boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
