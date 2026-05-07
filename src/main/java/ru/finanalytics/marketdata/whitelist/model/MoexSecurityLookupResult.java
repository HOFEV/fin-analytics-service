package ru.finanalytics.marketdata.whitelist.model;

public record MoexSecurityLookupResult(
        boolean found,
        String secid,
        String shortName
) {
}