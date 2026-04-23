package ru.finanalytics.marketdata.dto;

import java.time.LocalDateTime;

public record RawPayloadPreviewResponse(
        Long logId,
        String source,
        String requestName,
        int bodyLength,
        String preview,
        LocalDateTime fetchedAt
) {
}