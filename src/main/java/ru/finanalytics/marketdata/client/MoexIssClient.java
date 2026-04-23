package ru.finanalytics.marketdata.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MoexIssClient {

    private final RestClient moexIssRestClient;

    public MoexIssClient(@Qualifier("moexIssRestClient") RestClient moexIssRestClient) {
        this.moexIssRestClient = moexIssRestClient;
    }

    public String fetchBondSecuritiesColumnsXml() {
        return moexIssRestClient.get()
                .uri("/iss/engines/stock/markets/bonds/securities/columns.xml")
                .retrieve()
                .body(String.class);
    }

    public String fetchBondSecuritiesXml() {
        return moexIssRestClient.get()
                .uri("/iss/engines/stock/markets/bonds/securities.xml")
                .retrieve()
                .body(String.class);
    }
}