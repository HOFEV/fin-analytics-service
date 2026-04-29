package ru.finanalytics.analytics.bond.dto;

import java.math.BigDecimal;

public record BondCalculationResponse(
        Long bondId,
        String bondName,
        BigDecimal currentPrice,
        Integer lotSize,
        BigDecimal lotPrice,
        Long quantityLots,
        Long quantityBonds,
        BigDecimal usedAmount,
        BigDecimal unusedAmount,
        BigDecimal grossIncome,
        BigDecimal commissionAmount,
        BigDecimal taxAmount,
        BigDecimal netIncome,
        BigDecimal finalAmount,
        BigDecimal annualizedReturnPercent,
        String explanation
) {
}