package org.example.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;

public record TaxObjectDto(
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) Integer id,
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) Integer inspectorId,
    @NotNull @Positive Integer taxpayerId,
    @NotNull @Positive Integer typeId,
    @Size(max = 50) String cadastralNumber,
    @Size(max = 50) String registrationNumber,
    @NotNull @PositiveOrZero @Digits(integer = 13, fraction = 2) BigDecimal taxBase,
    @NotNull LocalDate registrationDate,
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) String inspectorName
) {

    @JsonIgnore
    @AssertTrue(message = "Укажите кадастровый или регистрационный номер")
    public boolean isIdentificationValid() {
        return (cadastralNumber != null && !cadastralNumber.isBlank())
                || (registrationNumber != null && !registrationNumber.isBlank());
    }
}
