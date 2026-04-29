package ru.finanalytics.catalog.bond.entity;

import jakarta.persistence.*;
import ru.finanalytics.catalog.issuer.entity.IssuerEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bonds")
public class BondEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "ticker", nullable = false, unique = true)
    private String ticker;

    @Column(name = "lot_size", nullable = false)
    private Integer lotSize;

    @Column(name = "isin")
    private String isin;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "issuer_id")
    private IssuerEntity issuer;

    @Column(name = "currency", nullable = false)
    private String currency;

    @Column(name = "nominal_value", nullable = false, precision = 19, scale = 4)
    private BigDecimal nominalValue;

    @Column(name = "current_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal currentPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "coupon_type", nullable = false)
    private CouponType couponType;

    @Column(name = "coupon_percent", nullable = false, precision = 10, scale = 4)
    private BigDecimal couponPercent;

    @Column(name = "coupon_frequency_per_year", nullable = false)
    private Integer couponFrequencyPerYear;

    @Column(name = "maturity_date", nullable = false)
    private LocalDate maturityDate;

    @Column(name = "risk_rating")
    private String riskRating;

    @Column(name = "annual_yield_percent", precision = 10, scale = 4)
    private BigDecimal annualYieldPercent;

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

    public BondEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getLotSize() {
        return lotSize;
    }

    public String getTicker() {
        return ticker;
    }

    public String getIsin() {
        return isin;
    }

    public IssuerEntity getIssuer() {
        return issuer;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getNominalValue() {
        return nominalValue;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public CouponType getCouponType() {
        return couponType;
    }

    public BigDecimal getCouponPercent() {
        return couponPercent;
    }

    public Integer getCouponFrequencyPerYear() {
        return couponFrequencyPerYear;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public String getRiskRating() {
        return riskRating;
    }

    public BigDecimal getAnnualYieldPercent() {
        return annualYieldPercent;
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

    public void setLotSize(Integer lotSize) {
        this.lotSize = lotSize;
    }

    public void setIsin(String isin) {
        this.isin = isin;
    }

    public void setIssuer(IssuerEntity issuer) {
        this.issuer = issuer;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setNominalValue(BigDecimal nominalValue) {
        this.nominalValue = nominalValue;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public void setCouponType(CouponType couponType) {
        this.couponType = couponType;
    }

    public void setCouponPercent(BigDecimal couponPercent) {
        this.couponPercent = couponPercent;
    }

    public void setCouponFrequencyPerYear(Integer couponFrequencyPerYear) {
        this.couponFrequencyPerYear = couponFrequencyPerYear;
    }

    public void setMaturityDate(LocalDate maturityDate) {
        this.maturityDate = maturityDate;
    }

    public void setRiskRating(String riskRating) {
        this.riskRating = riskRating;
    }

    public void setAnnualYieldPercent(BigDecimal annualYieldPercent) {
        this.annualYieldPercent = annualYieldPercent;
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