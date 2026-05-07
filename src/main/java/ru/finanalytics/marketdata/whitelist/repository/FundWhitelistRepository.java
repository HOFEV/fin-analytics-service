package ru.finanalytics.marketdata.whitelist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.finanalytics.marketdata.whitelist.entity.FundWhitelistEntity;

import java.util.List;
import java.util.Optional;

public interface FundWhitelistRepository extends JpaRepository<FundWhitelistEntity, Long> {

    List<FundWhitelistEntity> findAllByIsActiveTrueOrderByDisplayOrderAsc();

    List<FundWhitelistEntity> findAllByIsActiveTrueAndMoexSecidIsNotNullOrderByDisplayOrderAsc();

    Optional<FundWhitelistEntity> findByRequestedCodeIgnoreCase(String requestedCode);
}