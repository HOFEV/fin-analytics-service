package ru.finanalytics.catalog.fund.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.finanalytics.catalog.fund.entity.FundEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface FundRepository extends JpaRepository<FundEntity, Long>, JpaSpecificationExecutor<FundEntity> {

    @Override
    Page<FundEntity> findAll(Specification<FundEntity> spec, Pageable pageable);

    Optional<FundEntity> findById(Long id);

    List<FundEntity> findAllByTickerIn(Collection<String> tickers);
}