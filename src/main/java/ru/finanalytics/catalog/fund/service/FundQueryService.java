package ru.finanalytics.catalog.fund.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.finanalytics.catalog.fund.dto.FundDetailsResponse;
import ru.finanalytics.catalog.fund.dto.FundListItemResponse;
import ru.finanalytics.catalog.fund.dto.FundSearchCriteria;
import ru.finanalytics.catalog.fund.entity.FundEntity;
import ru.finanalytics.catalog.fund.repository.FundRepository;
import ru.finanalytics.catalog.fund.repository.FundSpecifications;
import ru.finanalytics.common.api.PageResponse;
import ru.finanalytics.common.exception.ResourceNotFoundException;

@Service
public class FundQueryService {

    private final FundRepository fundRepository;

    public FundQueryService(FundRepository fundRepository) {
        this.fundRepository = fundRepository;
    }

    public PageResponse<FundListItemResponse> searchFunds(FundSearchCriteria criteria, Pageable pageable) {
        Page<FundListItemResponse> page = fundRepository
                .findAll(FundSpecifications.withFilters(criteria), pageable)
                .map(this::toListItemResponse);

        return PageResponse.from(page);
    }

    public FundDetailsResponse getFundById(Long id) {
        FundEntity fund = fundRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fund with id=" + id + " not found"));

        return toDetailsResponse(fund);
    }

    private FundListItemResponse toListItemResponse(FundEntity fund) {
        return new FundListItemResponse(
                fund.getId(),
                fund.getName(),
                fund.getTicker(),
                fund.getCurrentPrice(),
                fund.getReturn1yPercent(),
                fund.getMinInvestmentAmount(),
                fund.getLastMarketDataAt()
        );
    }

    private FundDetailsResponse toDetailsResponse(FundEntity fund) {
        return new FundDetailsResponse(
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