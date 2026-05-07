package ru.finanalytics.marketdata.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MoexIssClient {

    private static final String BOND_COLUMNS = String.join(",",
            "SECID",
            "BOARDID",
            "SHORTNAME",
            "SECNAME",
            "PREVWAPRICE",
            "YIELDATPREVWAPRICE",
            "COUPONVALUE",
            "PREVPRICE",
            "LOTSIZE",
            "FACEVALUE",
            "STATUS",
            "MATDATE",
            "COUPONPERIOD",
            "PREVLEGALCLOSEPRICE",
            "ISIN",
            "CURRENCYID",
            "COUPONPERCENT",
            "BONDTYPE"
    );

    private final RestClient moexIssRestClient;

    public MoexIssClient(@Qualifier("moexIssRestClient") RestClient moexIssRestClient) {
        this.moexIssRestClient = moexIssRestClient;
    }

    public String fetchBondSecuritiesPageXml(int start) {
        return moexIssRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/iss/engines/stock/markets/bonds/securities.xml")
                        .queryParam("iss.meta", "off")
                        .queryParam("iss.only", "securities")
                        .queryParam("securities.columns", BOND_COLUMNS)
                        .queryParam("start", start)
                        .build())
                .retrieve()
                .body(String.class);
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

    public String fetchSecuritySpecificationXml(String securityCode) {
        return moexIssRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/iss/securities/{security}.xml")
                        .build(securityCode))
                .retrieve()
                .body(String.class);
    }

    public String fetchFundMarketSnapshotXml(String moexSecid) {
        return moexIssRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/iss/engines/stock/markets/shares/securities/{security}.xml")
                        .queryParam("iss.meta", "off")
                        .queryParam("iss.only", "securities,marketdata,marketdata_yields")
                        .queryParam("marketprice_board", "1")
                        .build(moexSecid))
                .retrieve()
                .body(String.class);
    }

    public String fetchFundDailyCandlesXml(String boardId, String moexSecid, String from, String till) {
        return moexIssRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/iss/engines/stock/markets/shares/boards/{board}/securities/{security}/candles.xml")
                        .queryParam("iss.meta", "off")
                        .queryParam("iss.only", "candles")
                        .queryParam("interval", "24")
                        .queryParam("from", from)
                        .queryParam("till", till)
                        .build(boardId, moexSecid))
                .retrieve()
                .body(String.class);
    }
}