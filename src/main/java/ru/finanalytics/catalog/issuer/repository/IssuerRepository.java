package ru.finanalytics.catalog.issuer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.finanalytics.catalog.issuer.entity.IssuerEntity;

public interface IssuerRepository extends JpaRepository<IssuerEntity, Long> {
}