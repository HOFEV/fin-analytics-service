package ru.finanalytics.catalog.bond.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BondDetailsResponse(
        Long id,
        String name,
        String ticker,
        String isin,
        String issuerName,
        BigDecimal nominalValue,
        BigDecimal currentPrice,
        Integer lotSize,
        String couponType,
        BigDecimal couponPercent,
        Integer couponFrequencyPerYear,
        LocalDate maturityDate,
        String riskRating,
        BigDecimal annualYieldPercent,
        BigDecimal minInvestmentAmount,
        String description,
        LocalDateTime lastMarketDataAt,

        String creditRating,
        String creditRatingAgency,
        LocalDate creditRatingDate,
        String creditRatingStatus,
        String creditRatingSource,
        LocalDateTime creditRatingCheckedAt
) {
}