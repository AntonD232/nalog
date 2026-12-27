package org.example.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;

public record TaxpayerDto(
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) Integer id,
    @NotBlank @Pattern(regexp = "[0-9]{12}") String inn,
    @NotBlank @Size(max = 50) String lastName,
    @NotBlank @Size(max = 50) String firstName,
    @Size(max = 50) String middleName,
    @NotNull @PastOrPresent LocalDate birthDate
) {
}
