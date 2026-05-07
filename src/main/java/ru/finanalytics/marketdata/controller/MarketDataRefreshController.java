package ru.finanalytics.marketdata.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.finanalytics.marketdata.dto.MarketDataRefreshResponse;
import ru.finanalytics.marketdata.fund.service.FundMarketDataRefreshService;
import ru.finanalytics.marketdata.service.BondMarketDataRefreshService;

@RestController
@RequestMapping("/api/market-data/refresh")
public class MarketDataRefreshController {

    private final BondMarketDataRefreshService bondMarketDataRefreshService;
    private final FundMarketDataRefreshService fundMarketDataRefreshService;

    public MarketDataRefreshController(
            BondMarketDataRefreshService bondMarketDataRefreshService,
            FundMarketDataRefreshService fundMarketDataRefreshService
    ) {
        this.bondMarketDataRefreshService = bondMarketDataRefreshService;
        this.fundMarketDataRefreshService = fundMarketDataRefreshService;
    }

    @PostMapping("/bonds")
    public MarketDataRefreshResponse refreshBonds() {
        return bondMarketDataRefreshService.refreshBondsFromMoex();
    }

    @PostMapping("/funds")
    public MarketDataRefreshResponse refreshFunds() {
        return fundMarketDataRefreshService.refreshFundsFromMoex();
    }
}