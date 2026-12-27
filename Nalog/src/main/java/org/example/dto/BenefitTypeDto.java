package org.example.dto;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;

public record BenefitTypeDto(
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) Integer id,
    @NotBlank @Size(max = 100) String name,
    @Size(max = 250) String description
) {
}
