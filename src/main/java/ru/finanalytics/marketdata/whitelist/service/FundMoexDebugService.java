package ru.finanalytics.marketdata.whitelist.service;

import org.springframework.stereotype.Service;
import ru.finanalytics.common.exception.BusinessRuleException;
import ru.finanalytics.common.exception.ResourceNotFoundException;
import ru.finanalytics.marketdata.client.MoexIssClient;
import ru.finanalytics.marketdata.dto.RawPayloadPreviewResponse;
import ru.finanalytics.marketdata.entity.MarketDataRefreshLogEntity;
import ru.finanalytics.marketdata.model.RefreshAssetType;
import ru.finanalytics.marketdata.model.RefreshSource;
import ru.finanalytics.marketdata.model.RefreshStatus;
import ru.finanalytics.marketdata.repository.MarketDataRefreshLogRepository;
import ru.finanalytics.marketdata.whitelist.entity.FundWhitelistEntity;
import ru.finanalytics.marketdata.whitelist.repository.FundWhitelistRepository;

import java.time.LocalDateTime;

@Service
public class FundMoexDebugService {

    private static final int PREVIEW_LIMIT = 5000;

    private final FundWhitelistRepository fundWhitelistRepository;
    private final MoexIssClient moexIssClient;
    private final MarketDataRefreshLogRepository refreshLogRepository;

    public FundMoexDebugService(
            FundWhitelistRepository fundWhitelistRepository,
            MoexIssClient moexIssClient,
            MarketDataRefreshLogRepository refreshLogRepository
    ) {
        this.fundWhitelistRepository = fundWhitelistRepository;
        this.moexIssClient = moexIssClient;
        this.refreshLogRepository = refreshLogRepository;
    }

    public RawPayloadPreviewResponse fetchFundSpecificationPreview(String requestedCode) {
        FundWhitelistEntity whitelistEntry = fundWhitelistRepository.findByRequestedCodeIgnoreCase(requestedCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fund whitelist entry with requestedCode=" + requestedCode + " not found"
                ));

        if (whitelistEntry.getMoexSecid() == null || whitelistEntry.getMoexSecid().isBlank()) {
            throw new BusinessRuleException(
                    "Fund whitelist entry with requestedCode=" + requestedCode + " has no resolved moexSecid"
            );
        }

        MarketDataRefreshLogEntity log = new MarketDataRefreshLogEntity();
        log.setAssetType(RefreshAssetType.FUNDS);
        log.setSource(RefreshSource.MOEX_ISS);
        log.setStatus(RefreshStatus.STARTED);
        log.setStartedAt(LocalDateTime.now());
        log.setMessage("Started fund debug fetch for requestedCode=" + requestedCode
                + ", moexSecid=" + whitelistEntry.getMoexSecid());

        log = refreshLogRepository.save(log);

        try {
            String body = moexIssClient.fetchSecuritySpecificationXml(whitelistEntry.getMoexSecid());

            log.setStatus(RefreshStatus.SUCCESS);
            log.setFinishedAt(LocalDateTime.now());
            log.setUpdatedItemsCount(0);
            log.setMessage("Fund debug fetch completed successfully for requestedCode=" + requestedCode
                    + ", moexSecid=" + whitelistEntry.getMoexSecid()
                    + ", bodyLength=" + body.length());

            refreshLogRepository.save(log);

            return new RawPayloadPreviewResponse(
                    log.getId(),
                    log.getSource().name(),
                    "fund-spec-" + whitelistEntry.getMoexSecid(),
                    body.length(),
                    truncate(body),
                    log.getFinishedAt()
            );
        } catch (RuntimeException ex) {
            log.setStatus(RefreshStatus.FAILED);
            log.setFinishedAt(LocalDateTime.now());
            log.setUpdatedItemsCount(0);
            log.setMessage("Fund debug fetch failed for requestedCode=" + requestedCode
                    + ", moexSecid=" + whitelistEntry.getMoexSecid()
                    + ", reason=" + ex.getMessage());

            refreshLogRepository.save(log);
            throw ex;
        }
    }

    private String truncate(String body) {
        if (body == null) {
            return "";
        }
        if (body.length() <= PREVIEW_LIMIT) {
            return body;
        }
        return body.substring(0, PREVIEW_LIMIT) + "\n...TRUNCATED...";
    }

    public RawPayloadPreviewResponse fetchFundMarketSnapshotPreview(String requestedCode) {
        FundWhitelistEntity whitelistEntry = fundWhitelistRepository.findByRequestedCodeIgnoreCase(requestedCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fund whitelist entry with requestedCode=" + requestedCode + " not found"
                ));

        if (whitelistEntry.getMoexSecid() == null || whitelistEntry.getMoexSecid().isBlank()) {
            throw new BusinessRuleException(
                    "Fund whitelist entry with requestedCode=" + requestedCode + " has no resolved moexSecid"
            );
        }

        MarketDataRefreshLogEntity log = new MarketDataRefreshLogEntity();
        log.setAssetType(RefreshAssetType.FUNDS);
        log.setSource(RefreshSource.MOEX_ISS);
        log.setStatus(RefreshStatus.STARTED);
        log.setStartedAt(LocalDateTime.now());
        log.setMessage("Started fund market snapshot fetch for requestedCode=" + requestedCode
                + ", moexSecid=" + whitelistEntry.getMoexSecid());

        log = refreshLogRepository.save(log);

        try {
            String body = moexIssClient.fetchFundMarketSnapshotXml(whitelistEntry.getMoexSecid());

            log.setStatus(RefreshStatus.SUCCESS);
            log.setFinishedAt(LocalDateTime.now());
            log.setUpdatedItemsCount(0);
            log.setMessage("Fund market snapshot fetch completed successfully for requestedCode=" + requestedCode
                    + ", moexSecid=" + whitelistEntry.getMoexSecid()
                    + ", bodyLength=" + body.length());

            refreshLogRepository.save(log);

            return new RawPayloadPreviewResponse(
                    log.getId(),
                    log.getSource().name(),
                    "fund-market-" + whitelistEntry.getMoexSecid(),
                    body.length(),
                    truncate(body),
                    log.getFinishedAt()
            );
        } catch (RuntimeException ex) {
            log.setStatus(RefreshStatus.FAILED);
            log.setFinishedAt(LocalDateTime.now());
            log.setUpdatedItemsCount(0);
            log.setMessage("Fund market snapshot fetch failed for requestedCode=" + requestedCode
                    + ", moexSecid=" + whitelistEntry.getMoexSecid()
                    + ", reason=" + ex.getMessage());

            refreshLogRepository.save(log);
            throw ex;
        }
    }
}