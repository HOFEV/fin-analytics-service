package ru.finanalytics.catalog.bond.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.finanalytics.catalog.bond.dto.BondDetailsResponse;
import ru.finanalytics.catalog.bond.dto.BondListItemResponse;
import ru.finanalytics.catalog.bond.dto.BondSearchCriteria;
import ru.finanalytics.catalog.bond.entity.BondEntity;
import ru.finanalytics.catalog.bond.repository.BondRepository;
import ru.finanalytics.catalog.bond.repository.BondSpecifications;
import ru.finanalytics.common.api.PageResponse;
import ru.finanalytics.common.exception.ResourceNotFoundException;

@Service
public class BondQueryService {

    private final BondRepository bondRepository;

    public BondQueryService(BondRepository bondRepository) {
        this.bondRepository = bondRepository;
    }

    public PageResponse<BondListItemResponse> searchBonds(BondSearchCriteria criteria, Pageable pageable) {
        Page<BondListItemResponse> page = bondRepository
                .findAll(BondSpecifications.withFilters(criteria), pageable)
                .map(this::toListItemResponse);

        return PageResponse.from(page);
    }

    public BondDetailsResponse getBondById(Long id) {
        BondEntity bond = bondRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bond with id=" + id + " not found"));

        return toDetailsResponse(bond);
    }

    private BondListItemResponse toListItemResponse(BondEntity bond) {
        return new BondListItemResponse(
                bond.getId(),
                bond.getName(),
                bond.getTicker(),
                bond.getIssuer() != null ? bond.getIssuer().getName() : null,
                bond.getCurrentPrice(),
                bond.getAnnualYieldPercent(),
                bond.getMaturityDate(),
                bond.getRiskRating(),
                bond.getMinInvestmentAmount(),
                bond.getLastMarketDataAt()
        );
    }

    private BondDetailsResponse toDetailsResponse(BondEntity bond) {
        return new BondDetailsResponse(
                bond.getId(),
                bond.getName(),
                bond.getTicker(),
                bond.getIsin(),
                bond.getIssuer() != null ? bond.getIssuer().getName() : null,
                bond.getNominalValue(),
                bond.getCurrentPrice(),
                bond.getLotSize(),
                bond.getCouponType().name(),
                bond.getCouponPercent(),
                bond.getCouponFrequencyPerYear(),
                bond.getMaturityDate(),
                bond.getRiskRating(),
                bond.getAnnualYieldPercent(),
                bond.getMinInvestmentAmount(),
                bond.getDescription(),
                bond.getLastMarketDataAt()
        );
    }
}