package ru.finanalytics.marketdata.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.finanalytics.marketdata.dto.RawPayloadPreviewResponse;
import ru.finanalytics.marketdata.service.MoexBondDebugService;

@RestController
@RequestMapping("/api/market-data/debug/moex/bonds")
public class MarketDataDebugController {

    private final MoexBondDebugService moexBondDebugService;

    public MarketDataDebugController(MoexBondDebugService moexBondDebugService) {
        this.moexBondDebugService = moexBondDebugService;
    }

    @GetMapping("/columns")
    public RawPayloadPreviewResponse getBondColumnsPreview() {
        return moexBondDebugService.fetchBondColumnsPreview();
    }

    @GetMapping("/sample")
    public RawPayloadPreviewResponse getBondSamplePreview() {
        return moexBondDebugService.fetchBondSamplePreview();
    }
}