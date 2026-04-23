package ru.finanalytics.catalog.bond.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import ru.finanalytics.catalog.bond.dto.BondDetailsResponse;
import ru.finanalytics.catalog.bond.dto.BondListItemResponse;
import ru.finanalytics.catalog.bond.dto.BondSearchCriteria;
import ru.finanalytics.catalog.bond.service.BondQueryService;
import ru.finanalytics.common.api.PageResponse;
import ru.finanalytics.common.util.PageableUtils;

import java.math.BigDecimal;
import java.util.Set;

@RestController
@RequestMapping("/api/bonds")
public class BondController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "ticker",
            "currentPrice",
            "annualYieldPercent",
            "maturityDate",
            "minInvestmentAmount",
            "riskRating",
            "lastMarketDataAt"
    );

    private final BondQueryService bondQueryService;

    public BondController(BondQueryService bondQueryService) {
        this.bondQueryService = bondQueryService;
    }

    @GetMapping
    public PageResponse<BondListItemResponse> getBonds(
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal minYield,
            @RequestParam(required = false) BigDecimal maxYield,
            @RequestParam(required = false) String riskRating,
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        BondSearchCriteria criteria = new BondSearchCriteria(
                minPrice,
                maxPrice,
                minYield,
                maxYield,
                riskRating
        );

        Pageable safePageable = PageableUtils.sanitize(
                pageable,
                ALLOWED_SORT_FIELDS,
                Sort.by(Sort.Direction.ASC, "id")
        );

        return bondQueryService.searchBonds(criteria, safePageable);
    }

    @GetMapping("/{id}")
    public BondDetailsResponse getBondById(@PathVariable Long id) {
        return bondQueryService.getBondById(id);
    }
}