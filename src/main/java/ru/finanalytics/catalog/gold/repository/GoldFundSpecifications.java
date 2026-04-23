package ru.finanalytics.catalog.gold.repository;

import org.springframework.data.jpa.domain.Specification;
import ru.finanalytics.catalog.gold.dto.GoldFundSearchCriteria;
import ru.finanalytics.catalog.gold.entity.GoldFundEntity;

import java.math.BigDecimal;

public final class GoldFundSpecifications {

    private GoldFundSpecifications() {
    }

    public static Specification<GoldFundEntity> withFilters(GoldFundSearchCriteria criteria) {
        return Specification.where(priceGreaterOrEqual(criteria.minPrice()))
                .and(priceLessOrEqual(criteria.maxPrice()))
                .and(returnGreaterOrEqual(criteria.minReturn1y()))
                .and(returnLessOrEqual(criteria.maxReturn1y()));
    }

    private static Specification<GoldFundEntity> priceGreaterOrEqual(BigDecimal minPrice) {
        return (root, query, cb) ->
                minPrice == null ? null : cb.greaterThanOrEqualTo(root.get("currentPrice"), minPrice);
    }

    private static Specification<GoldFundEntity> priceLessOrEqual(BigDecimal maxPrice) {
        return (root, query, cb) ->
                maxPrice == null ? null : cb.lessThanOrEqualTo(root.get("currentPrice"), maxPrice);
    }

    private static Specification<GoldFundEntity> returnGreaterOrEqual(BigDecimal minReturn1y) {
        return (root, query, cb) ->
                minReturn1y == null ? null : cb.greaterThanOrEqualTo(root.get("return1yPercent"), minReturn1y);
    }

    private static Specification<GoldFundEntity> returnLessOrEqual(BigDecimal maxReturn1y) {
        return (root, query, cb) ->
                maxReturn1y == null ? null : cb.lessThanOrEqualTo(root.get("return1yPercent"), maxReturn1y);
    }
}