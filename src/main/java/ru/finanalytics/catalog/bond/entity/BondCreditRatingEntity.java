package ru.finanalytics.catalog.bond.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bond_credit_rating")
public class BondCreditRatingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "isin", nullable = false, length = 12)
    private String isin;

    @Column(name = "secid")
    private String secid;

    @Column(name = "rating_value_raw")
    private String ratingValueRaw;

    @Column(name = "rating_value_normalized")
    private String ratingValueNormalized;

    @Column(name = "rating_agency")
    private String ratingAgency;

    @Column(name = "rating_scale")
    private String ratingScale;

    @Column(name = "rating_object_type")
    private String ratingObjectType;

    @Column(name = "rating_action")
    private String ratingAction;

    @Column(name = "rating_status")
    private String ratingStatus;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "rating_date")
    private LocalDate ratingDate;

    @Column(name = "source_name", nullable = false)
    private String sourceName;

    @Column(name = "source_url")
    private String sourceUrl;

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public BondCreditRatingEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getIsin() {
        return isin;
    }

    public String getSecid() {
        return secid;
    }

    public String getRatingValueRaw() {
        return ratingValueRaw;
    }

    public String getRatingValueNormalized() {
        return ratingValueNormalized;
    }

    public String getRatingAgency() {
        return ratingAgency;
    }

    public String getRatingScale() {
        return ratingScale;
    }

    public String getRatingObjectType() {
        return ratingObjectType;
    }

    public String getRatingAction() {
        return ratingAction;
    }

    public String getRatingStatus() {
        return ratingStatus;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public LocalDate getRatingDate() {
        return ratingDate;
    }

    public String getSourceName() {
        return sourceName;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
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

    public void setIsin(String isin) {
        this.isin = isin;
    }

    public void setSecid(String secid) {
        this.secid = secid;
    }

    public void setRatingValueRaw(String ratingValueRaw) {
        this.ratingValueRaw = ratingValueRaw;
    }

    public void setRatingValueNormalized(String ratingValueNormalized) {
        this.ratingValueNormalized = ratingValueNormalized;
    }

    public void setRatingAgency(String ratingAgency) {
        this.ratingAgency = ratingAgency;
    }

    public void setRatingScale(String ratingScale) {
        this.ratingScale = ratingScale;
    }

    public void setRatingObjectType(String ratingObjectType) {
        this.ratingObjectType = ratingObjectType;
    }

    public void setRatingAction(String ratingAction) {
        this.ratingAction = ratingAction;
    }

    public void setRatingStatus(String ratingStatus) {
        this.ratingStatus = ratingStatus;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public void setRatingDate(LocalDate ratingDate) {
        this.ratingDate = ratingDate;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public void setCheckedAt(LocalDateTime checkedAt) {
        this.checkedAt = checkedAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}