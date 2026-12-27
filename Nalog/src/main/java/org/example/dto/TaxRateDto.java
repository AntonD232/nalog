package org.example.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;

public record TaxRateDto(
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) Integer id,
    @NotNull @Positive Integer taxTypeId,
    @NotNull @Min(1900) Integer year,
    @NotNull @PositiveOrZero @Digits(integer = 6, fraction = 4) BigDecimal rate
) {
}
