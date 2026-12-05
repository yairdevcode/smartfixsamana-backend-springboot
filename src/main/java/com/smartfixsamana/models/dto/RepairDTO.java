package com.smartfixsamana.models.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.PositiveOrZero;

public record RepairDTO(
        Long customerId,
        Long phoneId,
        String fault,
        String state,
        LocalDate date,
        @PositiveOrZero Double laborCost
) {
}
