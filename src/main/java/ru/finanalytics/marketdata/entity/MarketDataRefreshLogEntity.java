package ru.finanalytics.marketdata.entity;

import jakarta.persistence.*;
import ru.finanalytics.marketdata.model.RefreshAssetType;
import ru.finanalytics.marketdata.model.RefreshSource;
import ru.finanalytics.marketdata.model.RefreshStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "market_data_refresh_log")
public class MarketDataRefreshLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "asset_type", nullable = false)
    private RefreshAssetType assetType;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private RefreshSource source;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RefreshStatus status;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @Column(name = "updated_items_count")
    private Integer updatedItemsCount;

    @Column(name = "message")
    private String message;

    public MarketDataRefreshLogEntity() {
    }

    public Long getId() {
        return id;
    }

    public RefreshAssetType getAssetType() {
        return assetType;
    }

    public RefreshSource getSource() {
        return source;
    }

    public RefreshStatus getStatus() {
        return status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public Integer getUpdatedItemsCount() {
        return updatedItemsCount;
    }

    public String getMessage() {
        return message;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setAssetType(RefreshAssetType assetType) {
        this.assetType = assetType;
    }

    public void setSource(RefreshSource source) {
        this.source = source;
    }

    public void setStatus(RefreshStatus status) {
        this.status = status;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }

    public void setUpdatedItemsCount(Integer updatedItemsCount) {
        this.updatedItemsCount = updatedItemsCount;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}