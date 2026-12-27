package org.example.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ChargeRequest(
    @NotNull @Positive Integer objectId,
    @NotNull @Positive Integer taxTypeId,
    @NotNull @Min(1900) Integer year,
    @NotNull @PositiveOrZero @Digits(integer = 13, fraction = 2) BigDecimal amount
) {}
