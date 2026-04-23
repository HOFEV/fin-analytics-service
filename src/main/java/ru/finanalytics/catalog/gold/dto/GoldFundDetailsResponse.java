package ru.finanalytics.catalog.gold.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GoldFundDetailsResponse(
        Long id,
        String name,
        String ticker,
        String currency,
        BigDecimal currentPrice,
        BigDecimal return1yPercent,
        BigDecimal minInvestmentAmount,
        String description,
        LocalDateTime lastMarketDataAt
) {
}