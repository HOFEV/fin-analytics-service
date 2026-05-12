package ru.finanalytics.marketdata.rating.service;

import ru.finanalytics.marketdata.rating.model.RawBondRatingResult;

import java.util.Optional;

public interface RatingProvider {

    Optional<RawBondRatingResult> findIssueRatingByIsin(String isin);

    String getProviderName();
}