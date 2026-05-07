package ru.finanalytics.marketdata.whitelist.service;

import org.springframework.stereotype.Service;
import ru.finanalytics.marketdata.client.MoexIssClient;
import ru.finanalytics.marketdata.whitelist.dto.FundWhitelistResolutionResponse;
import ru.finanalytics.marketdata.whitelist.entity.FundWhitelistEntity;
import ru.finanalytics.marketdata.whitelist.model.MoexSecurityLookupResult;
import ru.finanalytics.marketdata.whitelist.repository.FundWhitelistRepository;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class FundWhitelistResolutionService {

    private final FundWhitelistRepository fundWhitelistRepository;
    private final MoexIssClient moexIssClient;
    private final MoexSecuritySpecificationParser parser;

    public FundWhitelistResolutionService(
            FundWhitelistRepository fundWhitelistRepository,
            MoexIssClient moexIssClient,
            MoexSecuritySpecificationParser parser
    ) {
        this.fundWhitelistRepository = fundWhitelistRepository;
        this.moexIssClient = moexIssClient;
        this.parser = parser;
    }

    public List<FundWhitelistResolutionResponse> resolveActiveWhitelist() {
        return fundWhitelistRepository.findAllByIsActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(this::resolveOne)
                .toList();
    }

    private FundWhitelistResolutionResponse resolveOne(FundWhitelistEntity entity) {
        List<String> candidates = buildCandidates(entity.getRequestedCode());

        for (String candidate : candidates) {
            try {
                String xml = moexIssClient.fetchSecuritySpecificationXml(candidate);
                MoexSecurityLookupResult result = parser.parse(xml);

                if (result.found()) {
                    return new FundWhitelistResolutionResponse(
                            entity.getId(),
                            entity.getRequestedCode(),
                            candidates,
                            true,
                            result.secid(),
                            result.shortName(),
                            entity.getNote()
                    );
                }
            } catch (RuntimeException ignored) {
                // Для debug-режима просто продолжаем проверять следующий кандидат.
            }
        }

        return new FundWhitelistResolutionResponse(
                entity.getId(),
                entity.getRequestedCode(),
                candidates,
                false,
                null,
                null,
                entity.getNote()
        );
    }

    private List<String> buildCandidates(String requestedCode) {
        Set<String> candidates = new LinkedHashSet<>();

        if (requestedCode != null && !requestedCode.isBlank()) {
            candidates.add(requestedCode.trim());

            if (requestedCode.endsWith("@")) {
                String trimmed = requestedCode.substring(0, requestedCode.length() - 1).trim();
                if (!trimmed.isBlank()) {
                    candidates.add(trimmed);
                }
            }
        }

        return new ArrayList<>(candidates);
    }
}