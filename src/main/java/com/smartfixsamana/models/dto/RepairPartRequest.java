package com.smartfixsamana.models.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record RepairPartRequest(
        @NotNull Long partCatalogId,
        @Positive Integer quantity,
        @PositiveOrZero Double priceCharged
) {
}
