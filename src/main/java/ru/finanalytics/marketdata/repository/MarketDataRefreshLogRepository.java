package ru.finanalytics.marketdata.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.finanalytics.marketdata.entity.MarketDataRefreshLogEntity;

public interface MarketDataRefreshLogRepository extends JpaRepository<MarketDataRefreshLogEntity, Long> {
}