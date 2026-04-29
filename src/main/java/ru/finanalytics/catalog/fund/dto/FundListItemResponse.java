package ru.finanalytics.catalog.fund.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FundListItemResponse(
        Long id,
        String name,
        String ticker,
        BigDecimal currentPrice,
        BigDecimal return1yPercent,
        BigDecimal minInvestmentAmount,
        LocalDateTime lastMarketDataAt
) {
}