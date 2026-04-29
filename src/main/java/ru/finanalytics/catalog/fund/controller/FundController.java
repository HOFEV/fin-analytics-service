package ru.finanalytics.catalog.fund.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import ru.finanalytics.catalog.fund.dto.FundDetailsResponse;
import ru.finanalytics.catalog.fund.dto.FundListItemResponse;
import ru.finanalytics.catalog.fund.dto.FundSearchCriteria;
import ru.finanalytics.catalog.fund.service.FundQueryService;
import ru.finanalytics.common.api.PageResponse;
import ru.finanalytics.common.util.PageableUtils;

import java.math.BigDecimal;
import java.util.Set;

@RestController
@RequestMapping("/api/funds")
public class FundController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "ticker",
            "currentPrice",
            "return1yPercent",
            "minInvestmentAmount",
            "lastMarketDataAt"
    );

    private final FundQueryService fundQueryService;

    public FundController(FundQueryService fundQueryService) {
        this.fundQueryService = fundQueryService;
    }

    @GetMapping
    public PageResponse<FundListItemResponse> getFunds(
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal minReturn1y,
            @RequestParam(required = false) BigDecimal maxReturn1y,
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        FundSearchCriteria criteria = new FundSearchCriteria(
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

        return fundQueryService.searchFunds(criteria, safePageable);
    }

    @GetMapping("/{id}")
    public FundDetailsResponse getFundById(@PathVariable Long id) {
        return fundQueryService.getFundById(id);
    }
}