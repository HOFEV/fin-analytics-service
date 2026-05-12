package ru.finanalytics.marketdata.rating.model;

import java.time.LocalDate;

public record RawBondRatingResult(
        String isin,
        String secid,
        String ratingValueRaw,
        String ratingAgency,
        String ratingScale,
        String ratingObjectType,
        String ratingAction,
        String ratingStatus,
        LocalDate ratingDate,
        String sourceUrl
) {
}