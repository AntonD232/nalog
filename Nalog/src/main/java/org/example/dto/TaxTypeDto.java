package org.example.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;

public record TaxTypeDto(
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) Integer id,
    @NotBlank @Size(max = 100) String name,
    @NotNull @PositiveOrZero @Digits(integer = 6, fraction = 4) BigDecimal rate,
    @Size(max = 250) String description
) {
}
