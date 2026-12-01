package com.berkay.ecommerce_management.responseDto;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String sku,
        boolean active,
        Long categoryId,
        String categoryName

) {
}
