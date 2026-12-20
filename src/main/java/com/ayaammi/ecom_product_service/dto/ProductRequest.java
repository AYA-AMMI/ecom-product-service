package com.ayaammi.ecom_product_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "skuCode is required")
        String skuCode,

        @NotBlank(message = "name is required")
        String name,

        String description,

        @NotNull(message = "price is required")
        @Positive(message = "price must be strictly positive")
        BigDecimal price,

        String category
) {
}
