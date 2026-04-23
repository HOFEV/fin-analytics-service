package ru.finanalytics.marketdata.dto;

import java.time.LocalDateTime;

public record MarketDataRefreshResponse(
        Long logId,
        String assetType,
        String source,
        String status,
        int updatedItemsCount,
        LocalDateTime startedAt,
        LocalDateTime finishedAt,
        String message
) {
}