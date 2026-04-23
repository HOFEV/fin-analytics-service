package ru.finanalytics.catalog.bond.service;

import org.springframework.stereotype.Service;
import ru.finanalytics.catalog.bond.dto.BondDetailsResponse;
import ru.finanalytics.catalog.bond.dto.BondListItemResponse;
import ru.finanalytics.catalog.bond.entity.BondEntity;
import ru.finanalytics.catalog.bond.repository.BondRepository;
import ru.finanalytics.common.exception.ResourceNotFoundException;

import java.util.List;

@Service
public class BondQueryService {

    private final BondRepository bondRepository;

    public BondQueryService(BondRepository bondRepository) {
        this.bondRepository = bondRepository;
    }

    public List<BondListItemResponse> getAllBonds() {
        return bondRepository.findAllByOrderByIdAsc()
                .stream()
                .map(this::toListItemResponse)
                .toList();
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
                bond.getIssuer().getName(),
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
                bond.getIssuer().getName(),
                bond.getNominalValue(),
                bond.getCurrentPrice(),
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