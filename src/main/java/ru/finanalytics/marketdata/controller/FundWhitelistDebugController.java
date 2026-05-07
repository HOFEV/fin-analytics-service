package ru.finanalytics.marketdata.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.finanalytics.marketdata.whitelist.dto.FundWhitelistResolutionResponse;
import ru.finanalytics.marketdata.whitelist.service.FundWhitelistResolutionService;

import java.util.List;

@RestController
@RequestMapping("/api/market-data/debug/moex/funds/whitelist")
public class FundWhitelistDebugController {

    private final FundWhitelistResolutionService fundWhitelistResolutionService;

    public FundWhitelistDebugController(FundWhitelistResolutionService fundWhitelistResolutionService) {
        this.fundWhitelistResolutionService = fundWhitelistResolutionService;
    }

    @GetMapping("/resolve")
    public List<FundWhitelistResolutionResponse> resolveWhitelist() {
        return fundWhitelistResolutionService.resolveActiveWhitelist();
    }
}