package ru.finanalytics.marketdata.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.finanalytics.catalog.bond.entity.BondEntity;
import ru.finanalytics.catalog.bond.entity.CouponType;
import ru.finanalytics.catalog.bond.repository.BondRepository;
import ru.finanalytics.marketdata.client.MoexIssClient;
import ru.finanalytics.marketdata.dto.MarketDataRefreshResponse;
import ru.finanalytics.marketdata.entity.MarketDataRefreshLogEntity;
import ru.finanalytics.marketdata.model.MoexBondRawRecord;
import ru.finanalytics.marketdata.model.RefreshAssetType;
import ru.finanalytics.marketdata.model.RefreshSource;
import ru.finanalytics.marketdata.model.RefreshStatus;
import ru.finanalytics.marketdata.repository.MarketDataRefreshLogRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BondMarketDataRefreshService {

    private final MoexIssClient moexIssClient;
    private final MoexBondXmlParser moexBondXmlParser;
    private final BondRepository bondRepository;
    private final MarketDataRefreshLogRepository refreshLogRepository;

    public BondMarketDataRefreshService(
            MoexIssClient moexIssClient,
            MoexBondXmlParser moexBondXmlParser,
            BondRepository bondRepository,
            MarketDataRefreshLogRepository refreshLogRepository
    ) {
        this.moexIssClient = moexIssClient;
        this.moexBondXmlParser = moexBondXmlParser;
        this.bondRepository = bondRepository;
        this.refreshLogRepository = refreshLogRepository;
    }

    @Transactional
    public MarketDataRefreshResponse refreshBondsFromMoex() {
        LocalDateTime startedAt = LocalDateTime.now();

        MarketDataRefreshLogEntity log = new MarketDataRefreshLogEntity();
        log.setAssetType(RefreshAssetType.BONDS);
        log.setSource(RefreshSource.MOEX_ISS);
        log.setStatus(RefreshStatus.STARTED);
        log.setStartedAt(startedAt);
        log.setMessage("Started MOEX ISS bonds refresh");
        log = refreshLogRepository.save(log);

        try {
            List<MoexBondRawRecord> allRows = fetchAllRows();
            Map<String, MoexBondRawRecord> bestRowsBySecId = selectBestRows(allRows);
            int updated = upsertBonds(bestRowsBySecId.values());

            LocalDateTime finishedAt = LocalDateTime.now();

            log.setStatus(RefreshStatus.SUCCESS);
            log.setFinishedAt(finishedAt);
            log.setUpdatedItemsCount(updated);
            log.setMessage("MOEX ISS bonds refresh completed in single-request mode. Raw rows=" + allRows.size() + ", saved=" + updated);
            refreshLogRepository.save(log);

            return new MarketDataRefreshResponse(
                    log.getId(),
                    log.getAssetType().name(),
                    log.getSource().name(),
                    log.getStatus().name(),
                    updated,
                    log.getStartedAt(),
                    log.getFinishedAt(),
                    log.getMessage()
            );
        } catch (RuntimeException ex) {
            LocalDateTime finishedAt = LocalDateTime.now();

            log.setStatus(RefreshStatus.FAILED);
            log.setFinishedAt(finishedAt);
            log.setUpdatedItemsCount(0);
            log.setMessage("MOEX ISS bonds refresh failed: " + ex.getMessage());
            refreshLogRepository.save(log);

            throw ex;
        }
    }

    private List<MoexBondRawRecord> fetchAllRows() {
        System.out.println("MOEX fetch started: single request mode");

        String xml = moexIssClient.fetchBondSecuritiesPageXml(0);
        List<MoexBondRawRecord> rows = moexBondXmlParser.parseSecuritiesRows(xml);

        System.out.println("MOEX fetch completed: received rows count=" + rows.size());

        return rows;
    }

    private Map<String, MoexBondRawRecord> selectBestRows(List<MoexBondRawRecord> rows) {
        return rows.stream()
                .filter(this::isSupportedBond)
                .collect(Collectors.toMap(
                        MoexBondRawRecord::secId,
                        Function.identity(),
                        this::pickBetterRow,
                        LinkedHashMap::new
                ));
    }

    private boolean isSupportedBond(MoexBondRawRecord row) {
        if (row.secId() == null || row.secId().isBlank()) {
            return false;
        }
        if (!"A".equalsIgnoreCase(row.status())) {
            return false;
        }
        if (!isRub(row.currencyId())) {
            return false;
        }
        if (!isFixedCoupon(row.bondType())) {
            return false;
        }
        if (row.faceValue() == null) {
            return false;
        }
        if (row.couponPercent() == null) {
            return false;
        }
        if (row.maturityDate() == null) {
            return false;
        }
        if (resolvePricePercent(row) == null) {
            return false;
        }
        return row.lotSize() == null || row.lotSize() > 0;
    }

    private boolean isRub(String currencyId) {
        return "SUR".equalsIgnoreCase(currencyId) || "RUB".equalsIgnoreCase(currencyId);
    }

    private boolean isFixedCoupon(String bondType) {
        return bondType != null && bondType.toLowerCase().contains("фикс");
    }

    private MoexBondRawRecord pickBetterRow(MoexBondRawRecord left, MoexBondRawRecord right) {
        return score(right) > score(left) ? right : left;
    }

    private int score(MoexBondRawRecord row) {
        int score = 0;

        if ("A".equalsIgnoreCase(row.status())) {
            score += 100;
        }
        if (resolvePricePercent(row) != null) {
            score += 50;
        }
        if (row.yieldAtPrevWapPrice() != null && row.yieldAtPrevWapPrice().compareTo(BigDecimal.ZERO) > 0) {
            score += 20;
        }
        if (row.boardId() != null && row.boardId().startsWith("TQ")) {
            score += 10;
        }

        return score;
    }

    private int upsertBonds(Collection<MoexBondRawRecord> rows) {
        if (rows.isEmpty()) {
            return 0;
        }

        LocalDateTime now = LocalDateTime.now();

        List<String> tickers = rows.stream()
                .map(MoexBondRawRecord::secId)
                .toList();

        Map<String, BondEntity> existingByTicker = bondRepository.findAllByTickerIn(tickers).stream()
                .collect(Collectors.toMap(BondEntity::getTicker, Function.identity()));

        List<BondEntity> toSave = new ArrayList<>();

        for (MoexBondRawRecord row : rows) {
            BondEntity bond = existingByTicker.getOrDefault(row.secId(), new BondEntity());
            boolean isNew = bond.getId() == null;

            if (isNew) {
                bond.setCreatedAt(now);
            }

            BigDecimal currentPrice = calculateCurrentPrice(row);
            BigDecimal minInvestmentAmount = calculateMinInvestmentAmount(currentPrice, row.lotSize());
            BigDecimal annualYieldPercent = resolveAnnualYieldPercent(row, currentPrice);

            bond.setName(resolveBondName(row));
            bond.setTicker(row.secId());
            bond.setIsin(row.isin());
            bond.setIssuer(null);
            bond.setCurrency("RUB");
            bond.setNominalValue(scaleMoney(row.faceValue()));
            bond.setCurrentPrice(currentPrice);
            bond.setCouponType(CouponType.FIXED);
            bond.setCouponPercent(scalePercent(row.couponPercent()));
            bond.setCouponFrequencyPerYear(deriveCouponFrequencyPerYear(row.couponPeriod()));
            bond.setMaturityDate(row.maturityDate());
            bond.setRiskRating(null);
            bond.setAnnualYieldPercent(annualYieldPercent);
            bond.setMinInvestmentAmount(minInvestmentAmount);
            bond.setDescription(buildDescription(row));
            bond.setSource("MOEX_ISS");
            bond.setExternalId(row.secId());
            bond.setLastMarketDataAt(now);
            bond.setUpdatedAt(now);
            bond.setLotSize(resolveLotSize(row.lotSize()));

            toSave.add(bond);
        }

        bondRepository.saveAll(toSave);
        return toSave.size();
    }

    private Integer resolveLotSize(Integer lotSize) {
        if (lotSize == null || lotSize < 1) {
            return 1;
        }
        return lotSize;
    }

    private BigDecimal resolveAnnualYieldPercent(MoexBondRawRecord row, BigDecimal currentPrice) {
        if (row.faceValue() == null
                || row.couponPercent() == null
                || row.maturityDate() == null
                || currentPrice == null
                || currentPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        BigDecimal annualCouponIncome = row.faceValue()
                .multiply(row.couponPercent())
                .divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP);

        long daysToMaturity = ChronoUnit.DAYS.between(LocalDate.now(), row.maturityDate());

        if (daysToMaturity <= 0) {
            BigDecimal fallbackYield = annualCouponIncome
                    .divide(currentPrice, 8, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));

            return scaleNullablePercent(fallbackYield);
        }

        BigDecimal yearsToMaturity = BigDecimal.valueOf(daysToMaturity)
                .divide(BigDecimal.valueOf(365), 8, RoundingMode.HALF_UP);

        if (yearsToMaturity.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        BigDecimal annualizedRedemptionEffect = row.faceValue()
                .subtract(currentPrice)
                .divide(yearsToMaturity, 8, RoundingMode.HALF_UP);

        BigDecimal estimatedAnnualIncome = annualCouponIncome.add(annualizedRedemptionEffect);

        BigDecimal yieldPercent = estimatedAnnualIncome
                .divide(currentPrice, 8, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        return scaleNullablePercent(yieldPercent);
    }

    private String resolveBondName(MoexBondRawRecord row) {
        if (row.secName() != null && !row.secName().isBlank()) {
            return row.secName();
        }
        if (row.shortName() != null && !row.shortName().isBlank()) {
            return row.shortName();
        }
        return row.secId();
    }

    private BigDecimal calculateCurrentPrice(MoexBondRawRecord row) {
        BigDecimal pricePercent = resolvePricePercent(row);

        return row.faceValue()
                .multiply(pricePercent)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateMinInvestmentAmount(BigDecimal currentPrice, Integer lotSize) {
        int actualLotSize = (lotSize == null || lotSize < 1) ? 1 : lotSize;

        return currentPrice
                .multiply(BigDecimal.valueOf(actualLotSize))
                .setScale(4, RoundingMode.HALF_UP);
    }

    private BigDecimal resolvePricePercent(MoexBondRawRecord row) {
        if (row.prevPrice() != null) {
            return row.prevPrice();
        }
        if (row.prevWapPrice() != null) {
            return row.prevWapPrice();
        }
        return row.prevLegalClosePrice();
    }

    private Integer deriveCouponFrequencyPerYear(Integer couponPeriod) {
        if (couponPeriod == null || couponPeriod <= 0) {
            return 1;
        }

        int value = (int) Math.round(365.0 / couponPeriod);
        return Math.max(1, value);
    }

    private String buildDescription(MoexBondRawRecord row) {
        StringBuilder sb = new StringBuilder("Импортировано из MOEX ISS");
        if (row.bondType() != null && !row.bondType().isBlank()) {
            sb.append(". Тип: ").append(row.bondType());
        }
        if (row.boardId() != null && !row.boardId().isBlank()) {
            sb.append(". Board: ").append(row.boardId());
        }
        return sb.toString();
    }

    private BigDecimal scaleMoney(BigDecimal value) {
        return value.setScale(4, RoundingMode.HALF_UP);
    }

    private BigDecimal scalePercent(BigDecimal value) {
        return value.setScale(4, RoundingMode.HALF_UP);
    }

    private BigDecimal scaleNullablePercent(BigDecimal value) {
        return value == null ? null : value.setScale(4, RoundingMode.HALF_UP);
    }
}