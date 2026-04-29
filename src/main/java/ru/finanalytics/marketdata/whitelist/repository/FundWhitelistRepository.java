package ru.finanalytics.marketdata.whitelist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.finanalytics.marketdata.whitelist.entity.FundWhitelistEntity;

import java.util.List;

public interface FundWhitelistRepository extends JpaRepository<FundWhitelistEntity, Long> {

    List<FundWhitelistEntity> findAllByIsActiveTrueOrderByDisplayOrderAsc();
}