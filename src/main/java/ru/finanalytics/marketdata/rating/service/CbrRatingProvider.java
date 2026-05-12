package ru.finanalytics.marketdata.rating.service;

import org.springframework.stereotype.Service;
import ru.finanalytics.marketdata.rating.model.RawBondRatingResult;

import java.util.Optional;

@Service
public class CbrRatingProvider implements RatingProvider {

    @Override
    public Optional<RawBondRatingResult> findIssueRatingByIsin(String isin) {
        // TODO:
        // 1. Открыть https://ratings.cbr.ru/
        // 2. Ввести ISIN бумаги, по которой рейтинг точно есть
        // 3. В DevTools -> Network найти XHR/Fetch или понять HTML-механику поиска
        // 4. После этого заменить заглушку на реальный HTTP-клиент/парсер
        return Optional.empty();
    }

    @Override
    public String getProviderName() {
        return "CBR_RATING_REPOSITORY";
    }
}