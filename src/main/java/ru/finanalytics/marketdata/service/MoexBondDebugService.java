package ru.finanalytics.marketdata.service;

import org.springframework.stereotype.Service;
import ru.finanalytics.marketdata.client.MoexIssClient;
import ru.finanalytics.marketdata.dto.RawPayloadPreviewResponse;
import ru.finanalytics.marketdata.entity.MarketDataRefreshLogEntity;
import ru.finanalytics.marketdata.model.RefreshAssetType;
import ru.finanalytics.marketdata.model.RefreshSource;
import ru.finanalytics.marketdata.model.RefreshStatus;
import ru.finanalytics.marketdata.repository.MarketDataRefreshLogRepository;

import java.time.LocalDateTime;
import java.util.function.Supplier;

@Service
public class MoexBondDebugService {

    private static final int PREVIEW_LIMIT = 5000;

    private final MoexIssClient moexIssClient;
    private final MarketDataRefreshLogRepository refreshLogRepository;

    public MoexBondDebugService(
            MoexIssClient moexIssClient,
            MarketDataRefreshLogRepository refreshLogRepository
    ) {
        this.moexIssClient = moexIssClient;
        this.refreshLogRepository = refreshLogRepository;
    }

    public RawPayloadPreviewResponse fetchBondColumnsPreview() {
        return fetchPreview("bonds-columns", moexIssClient::fetchBondSecuritiesColumnsXml);
    }

    public RawPayloadPreviewResponse fetchBondSamplePreview() {
        return fetchPreview("bonds-securities-sample", moexIssClient::fetchBondSecuritiesXml);
    }

    private RawPayloadPreviewResponse fetchPreview(String requestName, Supplier<String> fetcher) {
        MarketDataRefreshLogEntity log = new MarketDataRefreshLogEntity();
        log.setAssetType(RefreshAssetType.BONDS);
        log.setSource(RefreshSource.MOEX_ISS);
        log.setStatus(RefreshStatus.STARTED);
        log.setStartedAt(LocalDateTime.now());
        log.setMessage("Started debug fetch: " + requestName);

        log = refreshLogRepository.save(log);

        try {
            String body = fetcher.get();

            log.setStatus(RefreshStatus.SUCCESS);
            log.setFinishedAt(LocalDateTime.now());
            log.setUpdatedItemsCount(0);
            log.setMessage("Debug fetch completed successfully: " + requestName + ", bodyLength=" + body.length());

            refreshLogRepository.save(log);

            return new RawPayloadPreviewResponse(
                    log.getId(),
                    log.getSource().name(),
                    requestName,
                    body.length(),
                    truncate(body),
                    log.getFinishedAt()
            );
        } catch (RuntimeException ex) {
            log.setStatus(RefreshStatus.FAILED);
            log.setFinishedAt(LocalDateTime.now());
            log.setUpdatedItemsCount(0);
            log.setMessage("Debug fetch failed: " + requestName + ", reason=" + ex.getMessage());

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
}