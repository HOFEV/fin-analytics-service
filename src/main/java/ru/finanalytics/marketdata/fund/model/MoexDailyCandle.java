package ru.finanalytics.marketdata.fund.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MoexDailyCandle(
        LocalDate beginDate,
        BigDecimal close
) {
}