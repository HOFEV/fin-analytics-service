package ru.finanalytics.catalog.bond.dto;

import java.math.BigDecimal;

public record BondSearchCriteria(
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal minYield,
        BigDecimal maxYield,
        String riskRating
) {
}