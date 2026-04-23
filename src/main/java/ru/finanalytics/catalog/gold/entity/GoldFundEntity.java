package ru.finanalytics.catalog.gold.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "gold_funds")
public class GoldFundEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "ticker", nullable = false, unique = true)
    private String ticker;

    @Column(name = "currency", nullable = false)
    private String currency;

    @Column(name = "current_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal currentPrice;

    @Column(name = "return_1y_percent", precision = 10, scale = 4)
    private BigDecimal return1yPercent;

    @Column(name = "min_investment_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal minInvestmentAmount;

    @Column(name = "description")
    private String description;

    @Column(name = "source", nullable = false)
    private String source;

    @Column(name = "external_id")
    private String externalId;

    @Column(name = "last_market_data_at")
    private LocalDateTime lastMarketDataAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public GoldFundEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTicker() {
        return ticker;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public BigDecimal getReturn1yPercent() {
        return return1yPercent;
    }

    public BigDecimal getMinInvestmentAmount() {
        return minInvestmentAmount;
    }

    public String getDescription() {
        return description;
    }

    public String getSource() {
        return source;
    }

    public String getExternalId() {
        return externalId;
    }

    public LocalDateTime getLastMarketDataAt() {
        return lastMarketDataAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public void setReturn1yPercent(BigDecimal return1yPercent) {
        this.return1yPercent = return1yPercent;
    }

    public void setMinInvestmentAmount(BigDecimal minInvestmentAmount) {
        this.minInvestmentAmount = minInvestmentAmount;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public void setLastMarketDataAt(LocalDateTime lastMarketDataAt) {
        this.lastMarketDataAt = lastMarketDataAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}