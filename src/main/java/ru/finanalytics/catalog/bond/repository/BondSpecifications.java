package ru.finanalytics.catalog.bond.repository;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import ru.finanalytics.catalog.bond.dto.BondSearchCriteria;
import ru.finanalytics.catalog.bond.entity.BondEntity;

import java.math.BigDecimal;

public final class BondSpecifications {

    private BondSpecifications() {
    }

    public static Specification<BondEntity> withFilters(BondSearchCriteria criteria) {
        return Specification.where(priceGreaterOrEqual(criteria.minPrice()))
                .and(priceLessOrEqual(criteria.maxPrice()))
                .and(yieldGreaterOrEqual(criteria.minYield()))
                .and(yieldLessOrEqual(criteria.maxYield()))
                .and(riskRatingEquals(criteria.riskRating()));
    }

    private static Specification<BondEntity> priceGreaterOrEqual(BigDecimal minPrice) {
        return (root, query, cb) ->
                minPrice == null ? null : cb.greaterThanOrEqualTo(root.get("currentPrice"), minPrice);
    }

    private static Specification<BondEntity> priceLessOrEqual(BigDecimal maxPrice) {
        return (root, query, cb) ->
                maxPrice == null ? null : cb.lessThanOrEqualTo(root.get("currentPrice"), maxPrice);
    }

    private static Specification<BondEntity> yieldGreaterOrEqual(BigDecimal minYield) {
        return (root, query, cb) ->
                minYield == null ? null : cb.greaterThanOrEqualTo(root.get("annualYieldPercent"), minYield);
    }

    private static Specification<BondEntity> yieldLessOrEqual(BigDecimal maxYield) {
        return (root, query, cb) ->
                maxYield == null ? null : cb.lessThanOrEqualTo(root.get("annualYieldPercent"), maxYield);
    }

    private static Specification<BondEntity> riskRatingEquals(String riskRating) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(riskRating)) {
                return null;
            }
            return cb.equal(
                    cb.lower(root.get("riskRating")),
                    riskRating.trim().toLowerCase()
            );
        };
    }
}