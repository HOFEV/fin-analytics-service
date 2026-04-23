package ru.finanalytics.catalog.gold.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import ru.finanalytics.catalog.gold.dto.GoldFundDetailsResponse;
import ru.finanalytics.catalog.gold.dto.GoldFundListItemResponse;
import ru.finanalytics.catalog.gold.dto.GoldFundSearchCriteria;
import ru.finanalytics.catalog.gold.service.GoldFundQueryService;
import ru.finanalytics.common.api.PageResponse;
import ru.finanalytics.common.util.PageableUtils;

import java.math.BigDecimal;
import java.util.Set;

@RestController
@RequestMapping("/api/gold-funds")
public class GoldFundController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "ticker",
            "currentPrice",
            "return1yPercent",
            "minInvestmentAmount",
            "lastMarketDataAt"
    );

    private final GoldFundQueryService goldFundQueryService;

    public GoldFundController(GoldFundQueryService goldFundQueryService) {
        this.goldFundQueryService = goldFundQueryService;
    }

    @GetMapping
    public PageResponse<GoldFundListItemResponse> getGoldFunds(
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal minReturn1y,
            @RequestParam(required = false) BigDecimal maxReturn1y,
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        GoldFundSearchCriteria criteria = new GoldFundSearchCriteria(
                minPrice,
                maxPrice,
                minReturn1y,
                maxReturn1y
        );

        Pageable safePageable = PageableUtils.sanitize(
                pageable,
                ALLOWED_SORT_FIELDS,
                Sort.by(Sort.Direction.ASC, "id")
        );

        return goldFundQueryService.searchGoldFunds(criteria, safePageable);
    }

    @GetMapping("/{id}")
    public GoldFundDetailsResponse getGoldFundById(@PathVariable Long id) {
        return goldFundQueryService.getGoldFundById(id);
    }
}