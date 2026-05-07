package ru.finanalytics.marketdata.fund.model;

import java.math.BigDecimal;

public record MoexFundMarketSnapshot(
        String secid,
        String boardId,
        String shortName,
        String secName,
        String isin,
        String currencyId,
        String status,
        Integer lotSize,
        BigDecimal prevPrice,
        BigDecimal prevWapPrice,
        BigDecimal marketPrice,
        BigDecimal marketPrice2,
        BigDecimal last
) {
}