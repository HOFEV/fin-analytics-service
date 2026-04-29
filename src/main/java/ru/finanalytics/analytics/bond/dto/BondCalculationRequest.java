package ru.finanalytics.analytics.bond.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BondCalculationRequest(
        @NotNull
        @DecimalMin(value = "0.01", message = "investmentAmount must be greater than 0")
        BigDecimal investmentAmount,

        @NotNull
        @Min(value = 1, message = "termMonths must be at least 1")
        Integer termMonths,

        @NotNull
        @DecimalMin(value = "0.0", message = "brokerCommissionPercent must be >= 0")
        @DecimalMax(value = "100.0", message = "brokerCommissionPercent must be <= 100")
        BigDecimal brokerCommissionPercent,

        @NotNull
        @DecimalMin(value = "0.0", message = "taxPercent must be >= 0")
        @DecimalMax(value = "100.0", message = "taxPercent must be <= 100")
        BigDecimal taxPercent
) {
}