package ru.finanalytics.catalog.gold.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.finanalytics.catalog.gold.entity.GoldFundEntity;

import java.util.List;

public interface GoldFundRepository extends JpaRepository<GoldFundEntity, Long> {

    List<GoldFundEntity> findAllByOrderByIdAsc();
}