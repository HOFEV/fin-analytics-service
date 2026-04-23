package ru.finanalytics.catalog.gold.dto;

import java.math.BigDecimal;

public record GoldFundSearchCriteria(
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal minReturn1y,
        BigDecimal maxReturn1y
) {
}