package ru.finanalytics.catalog.fund.dto;

import java.math.BigDecimal;

public record FundSearchCriteria(
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal minReturn1y,
        BigDecimal maxReturn1y
) {
}