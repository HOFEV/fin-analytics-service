package ru.finanalytics.marketdata.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.finanalytics.marketdata.dto.MarketDataRefreshResponse;
import ru.finanalytics.marketdata.rating.service.BondRatingService;

@Service
public class BondRefreshService {

    private static final Logger log = LoggerFactory.getLogger(BondRefreshService.class);

    private final BondMarketDataRefreshService bondMarketDataRefreshService;
    private final BondRatingService bondRatingService;

    public BondRefreshService(
            BondMarketDataRefreshService bondMarketDataRefreshService,
            BondRatingService bondRatingService
    ) {
        this.bondMarketDataRefreshService = bondMarketDataRefreshService;
        this.bondRatingService = bondRatingService;
    }

    public MarketDataRefreshResponse refreshBondsAndRatings() {
        MarketDataRefreshResponse marketResponse = bondMarketDataRefreshService.refreshBondsFromMoex();

        try {
            int ratingsUpdated = bondRatingService.refreshIssueRatings();
            log.info("Bond ratings refresh completed. Updated={}", ratingsUpdated);
        } catch (RuntimeException ex) {
            log.warn("Bond ratings refresh failed: {}", ex.getMessage());
        }

        return marketResponse;
    }
}