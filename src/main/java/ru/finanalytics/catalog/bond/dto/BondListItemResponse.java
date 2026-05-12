package ru.finanalytics.catalog.bond.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BondListItemResponse(
        Long id,
        String name,
        String ticker,
        String issuerName,
        BigDecimal currentPrice,
        BigDecimal annualYieldPercent,
        LocalDate maturityDate,
        String riskRating,
        BigDecimal minInvestmentAmount,
        LocalDateTime lastMarketDataAt,

        String creditRating,
        String creditRatingAgency,
        LocalDate creditRatingDate,
        String creditRatingStatus,
        String creditRatingSource,
        LocalDateTime creditRatingCheckedAt
) {
}