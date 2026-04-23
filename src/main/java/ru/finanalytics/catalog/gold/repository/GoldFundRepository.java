package ru.finanalytics.catalog.gold.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.domain.Specification;
import ru.finanalytics.catalog.gold.entity.GoldFundEntity;

public interface GoldFundRepository extends JpaRepository<GoldFundEntity, Long>, JpaSpecificationExecutor<GoldFundEntity> {

    @Override
    Page<GoldFundEntity> findAll(Specification<GoldFundEntity> spec, Pageable pageable);
}