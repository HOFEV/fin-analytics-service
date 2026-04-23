package ru.finanalytics.catalog.bond.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.finanalytics.catalog.bond.entity.BondEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BondRepository extends JpaRepository<BondEntity, Long>, JpaSpecificationExecutor<BondEntity> {

    @Override
    @EntityGraph(attributePaths = "issuer")
    Page<BondEntity> findAll(Specification<BondEntity> spec, Pageable pageable);

    @EntityGraph(attributePaths = "issuer")
    Optional<BondEntity> findById(Long id);

    List<BondEntity> findAllByTickerIn(Collection<String> tickers);
}