package ru.finanalytics.catalog.fund.repository;

import org.springframework.data.jpa.domain.Specification;
import ru.finanalytics.catalog.fund.dto.FundSearchCriteria;
import ru.finanalytics.catalog.fund.entity.FundEntity;

import java.math.BigDecimal;

public final class FundSpecifications {

    private FundSpecifications() {
    }

    public static Specification<FundEntity> withFilters(FundSearchCriteria criteria) {
        return Specification.where(priceGreaterOrEqual(criteria.minPrice()))
                .and(priceLessOrEqual(criteria.maxPrice()))
                .and(returnGreaterOrEqual(criteria.minReturn1y()))
                .and(returnLessOrEqual(criteria.maxReturn1y()));
    }

    private static Specification<FundEntity> priceGreaterOrEqual(BigDecimal minPrice) {
        return (root, query, cb) ->
                minPrice == null ? null : cb.greaterThanOrEqualTo(root.get("currentPrice"), minPrice);
    }

    private static Specification<FundEntity> priceLessOrEqual(BigDecimal maxPrice) {
        return (root, query, cb) ->
                maxPrice == null ? null : cb.lessThanOrEqualTo(root.get("currentPrice"), maxPrice);
    }

    private static Specification<FundEntity> returnGreaterOrEqual(BigDecimal minReturn1y) {
        return (root, query, cb) ->
                minReturn1y == null ? null : cb.greaterThanOrEqualTo(root.get("return1yPercent"), minReturn1y);
    }

    private static Specification<FundEntity> returnLessOrEqual(BigDecimal maxReturn1y) {
        return (root, query, cb) ->
                maxReturn1y == null ? null : cb.lessThanOrEqualTo(root.get("return1yPercent"), maxReturn1y);
    }
}