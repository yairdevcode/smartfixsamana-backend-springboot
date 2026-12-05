package com.smartfixsamana.models.dto;

import jakarta.validation.constraints.PositiveOrZero;

public record PartCatalogDTO(
        String name,
        String description,
        Long partTypeId,
        Long phoneId,
        @PositiveOrZero Integer quantity,
        @PositiveOrZero Integer minStock,
        @PositiveOrZero Double purchasePrice,
        @PositiveOrZero Double salePrice
) {
}
