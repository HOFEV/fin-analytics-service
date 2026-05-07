package ru.finanalytics.marketdata.fund.service;

import org.springframework.stereotype.Service;
import ru.finanalytics.catalog.fund.entity.FundEntity;
import ru.finanalytics.catalog.fund.repository.FundRepository;
import ru.finanalytics.marketdata.client.MoexIssClient;
import ru.finanalytics.marketdata.dto.MarketDataRefreshResponse;
import ru.finanalytics.marketdata.entity.MarketDataRefreshLogEntity;
import ru.finanalytics.marketdata.fund.model.MoexFundMarketSnapshot;
import ru.finanalytics.marketdata.model.RefreshAssetType;
import ru.finanalytics.marketdata.model.RefreshSource;
import ru.finanalytics.marketdata.model.RefreshStatus;
import ru.finanalytics.marketdata.repository.MarketDataRefreshLogRepository;
import ru.finanalytics.marketdata.whitelist.entity.FundWhitelistEntity;
import ru.finanalytics.marketdata.whitelist.repository.FundWhitelistRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FundMarketDataRefreshService {

    private final FundWhitelistRepository fundWhitelistRepository;
    private final FundRepository fundRepository;
    private final MoexIssClient moexIssClient;
    private final MoexFundMarketSnapshotXmlParser parser;
    private final MarketDataRefreshLogRepository refreshLogRepository;
    private final MoexFundDailyCandlesXmlParser candlesParser;

    public FundMarketDataRefreshService(
            FundWhitelistRepository fundWhitelistRepository,
            FundRepository fundRepository,
            MoexIssClient moexIssClient,
            MoexFundMarketSnapshotXmlParser parser,
            MoexFundDailyCandlesXmlParser candlesParser,
            MarketDataRefreshLogRepository refreshLogRepository
    ) {
        this.fundWhitelistRepository = fundWhitelistRepository;
        this.fundRepository = fundRepository;
        this.moexIssClient = moexIssClient;
        this.parser = parser;
        this.candlesParser = candlesParser;
        this.refreshLogRepository = refreshLogRepository;
    }

    public MarketDataRefreshResponse refreshFundsFromMoex() {
        LocalDateTime startedAt = LocalDateTime.now();

        MarketDataRefreshLogEntity log = new MarketDataRefreshLogEntity();
        log.setAssetType(RefreshAssetType.FUNDS);
        log.setSource(RefreshSource.MOEX_ISS);
        log.setStatus(RefreshStatus.STARTED);
        log.setStartedAt(startedAt);
        log.setMessage("Started MOEX ISS funds refresh");
        log = refreshLogRepository.save(log);

        try {
            List<FundWhitelistEntity> whitelist = fundWhitelistRepository
                    .findAllByIsActiveTrueAndMoexSecidIsNotNullOrderByDisplayOrderAsc();

            Map<String, FundEntity> existingByTicker = fundRepository.findAllByTickerIn(
                            whitelist.stream().map(FundWhitelistEntity::getRequestedCode).toList()
                    ).stream()
                    .collect(Collectors.toMap(FundEntity::getTicker, Function.identity()));

            List<FundEntity> toSave = new ArrayList<>();
            LocalDateTime now = LocalDateTime.now();

            for (FundWhitelistEntity entry : whitelist) {
                String xml = moexIssClient.fetchFundMarketSnapshotXml(entry.getMoexSecid());
                MoexFundMarketSnapshot snapshot = parser.parse(xml);

                if (!isSupported(snapshot)) {
                    continue;
                }

                FundEntity fund = existingByTicker.getOrDefault(entry.getRequestedCode(), new FundEntity());
                boolean isNew = fund.getId() == null;

                if (isNew) {
                    fund.setCreatedAt(now);
                }

                BigDecimal currentPrice = resolveCurrentPrice(snapshot);
                BigDecimal minInvestmentAmount = calculateMinInvestmentAmount(currentPrice, snapshot.lotSize());

                fund.setName(resolveFundName(snapshot));
                fund.setTicker(entry.getRequestedCode());
                fund.setCurrency("RUB");
                fund.setCurrentPrice(scaleMoney(currentPrice));
                BigDecimal return1yPercent = calculateReturn1yPercent(snapshot, currentPrice);
                fund.setReturn1yPercent(return1yPercent);
                fund.setMinInvestmentAmount(scaleMoney(minInvestmentAmount));
                fund.setDescription(buildDescription(entry, snapshot));
                fund.setSource("MOEX_ISS");
                fund.setExternalId(snapshot.secid());
                fund.setLastMarketDataAt(now);
                fund.setUpdatedAt(now);

                toSave.add(fund);
            }

            fundRepository.saveAll(toSave);

            log.setStatus(RefreshStatus.SUCCESS);
            log.setFinishedAt(LocalDateTime.now());
            log.setUpdatedItemsCount(toSave.size());
            log.setMessage("MOEX ISS funds refresh completed. Saved=" + toSave.size());
            refreshLogRepository.save(log);

            return new MarketDataRefreshResponse(
                    log.getId(),
                    log.getAssetType().name(),
                    log.getSource().name(),
                    log.getStatus().name(),
                    toSave.size(),
                    log.getStartedAt(),
                    log.getFinishedAt(),
                    log.getMessage()
            );
        } catch (RuntimeException ex) {
            log.setStatus(RefreshStatus.FAILED);
            log.setFinishedAt(LocalDateTime.now());
            log.setUpdatedItemsCount(0);
            log.setMessage("MOEX ISS funds refresh failed: " + ex.getMessage());
            refreshLogRepository.save(log);
            throw ex;
        }
    }

    private BigDecimal calculateReturn1yPercent(MoexFundMarketSnapshot snapshot, BigDecimal currentPrice) {
        if (snapshot.boardId() == null || snapshot.boardId().isBlank()) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        String targetDate = now.minusYears(1).toLocalDate().toString();
        String from = now.minusYears(1).minusDays(7).toLocalDate().toString();
        String till = now.minusYears(1).plusDays(7).toLocalDate().toString();

        String xml = moexIssClient.fetchFundDailyCandlesXml(snapshot.boardId(), snapshot.secid(), from, till);
        List<ru.finanalytics.marketdata.fund.model.MoexDailyCandle> candles = candlesParser.parse(xml);

        if (candles.isEmpty()) {
            return null;
        }

        ru.finanalytics.marketdata.fund.model.MoexDailyCandle nearest = findNearestCandle(candles, targetDate);
        if (nearest == null || nearest.close() == null || nearest.close().compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        return currentPrice
                .subtract(nearest.close())
                .divide(nearest.close(), 8, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(4, RoundingMode.HALF_UP);
    }

    private ru.finanalytics.marketdata.fund.model.MoexDailyCandle findNearestCandle(
            List<ru.finanalytics.marketdata.fund.model.MoexDailyCandle> candles,
            String targetDate
    ) {
        java.time.LocalDate target = java.time.LocalDate.parse(targetDate);

        return candles.stream()
                .min(Comparator.comparingLong(candle ->
                        Math.abs(java.time.temporal.ChronoUnit.DAYS.between(candle.beginDate(), target))
                ))
                .orElse(null);
    }

    private boolean isSupported(MoexFundMarketSnapshot snapshot) {
        return snapshot.secid() != null
                && !snapshot.secid().isBlank()
                && "A".equalsIgnoreCase(snapshot.status())
                && resolveCurrentPrice(snapshot) != null;
    }

    private String resolveFundName(MoexFundMarketSnapshot snapshot) {
        if (snapshot.secName() != null && !snapshot.secName().isBlank()) {
            return snapshot.secName();
        }
        if (snapshot.shortName() != null && !snapshot.shortName().isBlank()) {
            return snapshot.shortName();
        }
        return snapshot.secid();
    }

    private BigDecimal resolveCurrentPrice(MoexFundMarketSnapshot snapshot) {
        if (positive(snapshot.marketPrice())) {
            return snapshot.marketPrice();
        }
        if (positive(snapshot.marketPrice2())) {
            return snapshot.marketPrice2();
        }
        if (positive(snapshot.last())) {
            return snapshot.last();
        }
        if (positive(snapshot.prevWapPrice())) {
            return snapshot.prevWapPrice();
        }
        if (positive(snapshot.prevPrice())) {
            return snapshot.prevPrice();
        }
        return null;
    }

    private boolean positive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    private BigDecimal calculateMinInvestmentAmount(BigDecimal currentPrice, Integer lotSize) {
        int actualLotSize = (lotSize == null || lotSize < 1) ? 1 : lotSize;
        return currentPrice.multiply(BigDecimal.valueOf(actualLotSize));
    }

    private String buildDescription(FundWhitelistEntity entry, MoexFundMarketSnapshot snapshot) {
        return "Импортировано из MOEX ISS. requestedCode="
                + entry.getRequestedCode()
                + ", moexSecid="
                + snapshot.secid()
                + ", ISIN="
                + snapshot.isin();
    }

    private BigDecimal scaleMoney(BigDecimal value) {
        return value.setScale(4, RoundingMode.HALF_UP);
    }
}