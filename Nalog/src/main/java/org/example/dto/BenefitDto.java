package org.example.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;

public record BenefitDto(
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) Integer id,
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) Integer inspectorId,
    @NotNull @Positive Integer taxpayerId,
    @NotNull @Positive Integer taxTypeId,
    @NotNull @Positive Integer benefitTypeId,
    @NotNull @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal reductionPercent,
    @NotNull LocalDate startDate,
    LocalDate endDate,
    @JsonProperty(access = JsonProperty.Access.READ_ONLY) String inspectorName
) {

    @JsonIgnore
    @AssertTrue(message = "Дата окончания не может быть раньше даты начала")
    public boolean isPeriodValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }
}
