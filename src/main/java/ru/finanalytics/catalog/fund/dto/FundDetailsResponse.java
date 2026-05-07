package ru.finanalytics.catalog.fund.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FundDetailsResponse(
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