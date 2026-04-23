package ru.finanalytics.catalog.gold.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.finanalytics.catalog.gold.dto.GoldFundDetailsResponse;
import ru.finanalytics.catalog.gold.dto.GoldFundListItemResponse;
import ru.finanalytics.catalog.gold.dto.GoldFundSearchCriteria;
import ru.finanalytics.catalog.gold.entity.GoldFundEntity;
import ru.finanalytics.catalog.gold.repository.GoldFundRepository;
import ru.finanalytics.catalog.gold.repository.GoldFundSpecifications;
import ru.finanalytics.common.api.PageResponse;
import ru.finanalytics.common.exception.ResourceNotFoundException;

@Service
public class GoldFundQueryService {

    private final GoldFundRepository goldFundRepository;

    public GoldFundQueryService(GoldFundRepository goldFundRepository) {
        this.goldFundRepository = goldFundRepository;
    }

    public PageResponse<GoldFundListItemResponse> searchGoldFunds(GoldFundSearchCriteria criteria, Pageable pageable) {
        Page<GoldFundListItemResponse> page = goldFundRepository
                .findAll(GoldFundSpecifications.withFilters(criteria), pageable)
                .map(this::toListItemResponse);

        return PageResponse.from(page);
    }

    public GoldFundDetailsResponse getGoldFundById(Long id) {
        GoldFundEntity fund = goldFundRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gold fund with id=" + id + " not found"));

        return toDetailsResponse(fund);
    }

    private GoldFundListItemResponse toListItemResponse(GoldFundEntity fund) {
        return new GoldFundListItemResponse(
                fund.getId(),
                fund.getName(),
                fund.getTicker(),
                fund.getCurrentPrice(),
                fund.getReturn1yPercent(),
                fund.getMinInvestmentAmount(),
                fund.getLastMarketDataAt()
        );
    }

    private GoldFundDetailsResponse toDetailsResponse(GoldFundEntity fund) {
        return new GoldFundDetailsResponse(
                fund.getId(),
                fund.getName(),
                fund.getTicker(),
                fund.getCurrency(),
                fund.getCurrentPrice(),
                fund.getReturn1yPercent(),
                fund.getMinInvestmentAmount(),
                fund.getDescription(),
                fund.getLastMarketDataAt()
        );
    }
}