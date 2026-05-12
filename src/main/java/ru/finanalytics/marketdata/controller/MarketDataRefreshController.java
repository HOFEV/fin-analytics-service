package ru.finanalytics.marketdata.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.finanalytics.marketdata.dto.MarketDataRefreshResponse;
import ru.finanalytics.marketdata.fund.service.FundMarketDataRefreshService;
import ru.finanalytics.marketdata.service.BondRefreshService;

@RestController
@RequestMapping("/api/market-data/refresh")
public class MarketDataRefreshController {

    private final BondRefreshService bondRefreshService;
    private final FundMarketDataRefreshService fundMarketDataRefreshService;

    public MarketDataRefreshController(
            BondRefreshService bondRefreshService,
            FundMarketDataRefreshService fundMarketDataRefreshService
    ) {
        this.bondRefreshService = bondRefreshService;
        this.fundMarketDataRefreshService = fundMarketDataRefreshService;
    }

    @PostMapping("/bonds")
    public MarketDataRefreshResponse refreshBonds() {
        return bondRefreshService.refreshBondsAndRatings();
    }

    @PostMapping("/funds")
    public MarketDataRefreshResponse refreshFunds() {
        return fundMarketDataRefreshService.refreshFundsFromMoex();
    }
}