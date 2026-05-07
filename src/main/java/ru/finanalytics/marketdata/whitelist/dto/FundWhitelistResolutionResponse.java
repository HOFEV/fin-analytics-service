package ru.finanalytics.marketdata.whitelist.dto;

import java.util.List;

public record FundWhitelistResolutionResponse(
        Long whitelistId,
        String requestedCode,
        List<String> attemptedCandidates,
        boolean resolved,
        String resolvedSecid,
        String instrumentName,
        String note
) {
}