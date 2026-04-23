package ru.finanalytics.catalog.bond.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.finanalytics.catalog.bond.entity.BondEntity;

import java.util.List;
import java.util.Optional;

public interface BondRepository extends JpaRepository<BondEntity, Long> {

    @EntityGraph(attributePaths = "issuer")
    List<BondEntity> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "issuer")
    Optional<BondEntity> findById(Long id);
}