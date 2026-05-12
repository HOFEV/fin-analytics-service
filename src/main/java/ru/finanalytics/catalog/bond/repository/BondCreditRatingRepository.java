package ru.finanalytics.catalog.bond.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.finanalytics.catalog.bond.entity.BondCreditRatingEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BondCreditRatingRepository extends JpaRepository<BondCreditRatingEntity, Long> {

    Optional<BondCreditRatingEntity> findByIsin(String isin);

    List<BondCreditRatingEntity> findAllByIsinIn(Collection<String> isins);
}