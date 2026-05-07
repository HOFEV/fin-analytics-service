package ru.finanalytics.marketdata.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.finanalytics.marketdata.dto.RawPayloadPreviewResponse;
import ru.finanalytics.marketdata.whitelist.service.FundMoexDebugService;

@RestController
@RequestMapping("/api/market-data/debug/moex/funds")
public class FundMoexDebugController {

    private final FundMoexDebugService fundMoexDebugService;

    public FundMoexDebugController(FundMoexDebugService fundMoexDebugService) {
        this.fundMoexDebugService = fundMoexDebugService;
    }

    @GetMapping("/{requestedCode}/spec")
    public RawPayloadPreviewResponse getFundSpecification(@PathVariable String requestedCode) {
        return fundMoexDebugService.fetchFundSpecificationPreview(requestedCode);
    }

    @GetMapping("/{requestedCode}/market")
    public RawPayloadPreviewResponse getFundMarketSnapshot(@PathVariable String requestedCode) {
        return fundMoexDebugService.fetchFundMarketSnapshotPreview(requestedCode);
    }
}