package ru.finanalytics.marketdata.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MoexBondRawRecord(
        String secId,
        String boardId,
        String shortName,
        String secName,
        BigDecimal prevWapPrice,
        BigDecimal yieldAtPrevWapPrice,
        BigDecimal couponValue,
        BigDecimal prevPrice,
        Integer lotSize,
        BigDecimal faceValue,
        String status,
        LocalDate maturityDate,
        Integer couponPeriod,
        BigDecimal prevLegalClosePrice,
        String isin,
        String currencyId,
        BigDecimal couponPercent,
        String bondType
) {
}