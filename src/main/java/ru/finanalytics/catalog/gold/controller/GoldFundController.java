package ru.finanalytics.catalog.gold.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.finanalytics.catalog.gold.dto.GoldFundDetailsResponse;
import ru.finanalytics.catalog.gold.dto.GoldFundListItemResponse;
import ru.finanalytics.catalog.gold.service.GoldFundQueryService;

import java.util.List;

@RestController
@RequestMapping("/api/gold-funds")
public class GoldFundController {

    private final GoldFundQueryService goldFundQueryService;

    public GoldFundController(GoldFundQueryService goldFundQueryService) {
        this.goldFundQueryService = goldFundQueryService;
    }

    @GetMapping
    public List<GoldFundListItemResponse> getAllGoldFunds() {
        return goldFundQueryService.getAllGoldFunds();
    }

    @GetMapping("/{id}")
    public GoldFundDetailsResponse getGoldFundById(@PathVariable Long id) {
        return goldFundQueryService.getGoldFundById(id);
    }
}