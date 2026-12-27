package org.example.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ChargeDto(
    Integer id,
    Integer calculatorId,
    Integer objectId,
    Integer taxTypeId,
    Integer year,
    BigDecimal amount,
    LocalDateTime createdAt,
    String calculatorName
) {
}
