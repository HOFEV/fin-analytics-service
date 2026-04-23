package ru.finanalytics.marketdata.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.finanalytics.marketdata.dto.MarketDataRefreshResponse;
import ru.finanalytics.marketdata.service.BondMarketDataRefreshService;

@RestController
@RequestMapping("/api/market-data/refresh")
public class MarketDataRefreshController {

    private final BondMarketDataRefreshService bondMarketDataRefreshService;

    public MarketDataRefreshController(BondMarketDataRefreshService bondMarketDataRefreshService) {
        this.bondMarketDataRefreshService = bondMarketDataRefreshService;
    }

    @PostMapping("/bonds")
    public MarketDataRefreshResponse refreshBonds() {
        return bondMarketDataRefreshService.refreshBondsFromMoex();
    }
}