package com.ayaammi.ecom_product_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        String id,
        String skuCode,
        String name,
        String description,
        BigDecimal price,
        String category,
        LocalDateTime createdAt
) {
}
