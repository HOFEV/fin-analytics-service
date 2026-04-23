package ru.finanalytics.catalog.gold.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GoldFundListItemResponse(
        Long id,
        String name,
        String ticker,
        BigDecimal currentPrice,
        BigDecimal return1yPercent,
        BigDecimal minInvestmentAmount,
        LocalDateTime lastMarketDataAt
) {
}