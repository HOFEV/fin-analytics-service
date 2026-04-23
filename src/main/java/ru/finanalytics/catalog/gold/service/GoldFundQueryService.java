package ru.finanalytics.catalog.gold.service;

import org.springframework.stereotype.Service;
import ru.finanalytics.catalog.gold.dto.GoldFundDetailsResponse;
import ru.finanalytics.catalog.gold.dto.GoldFundListItemResponse;
import ru.finanalytics.catalog.gold.entity.GoldFundEntity;
import ru.finanalytics.catalog.gold.repository.GoldFundRepository;
import ru.finanalytics.common.exception.ResourceNotFoundException;

import java.util.List;

@Service
public class GoldFundQueryService {

    private final GoldFundRepository goldFundRepository;

    public GoldFundQueryService(GoldFundRepository goldFundRepository) {
        this.goldFundRepository = goldFundRepository;
    }

    public List<GoldFundListItemResponse> getAllGoldFunds() {
        return goldFundRepository.findAllByOrderByIdAsc()
                .stream()
                .map(this::toListItemResponse)
                .toList();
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