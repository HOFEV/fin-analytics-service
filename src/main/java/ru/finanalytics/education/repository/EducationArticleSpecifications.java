package ru.finanalytics.education.repository;

import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import ru.finanalytics.education.dto.EducationArticleSearchCriteria;
import ru.finanalytics.education.entity.EducationArticleEntity;

public final class EducationArticleSpecifications {

    private EducationArticleSpecifications() {
    }

    public static Specification<EducationArticleEntity> withFilters(EducationArticleSearchCriteria criteria) {
        return Specification.where(categoryEquals(criteria.category()))
                .and(searchContains(criteria.search()));
    }

    private static Specification<EducationArticleEntity> categoryEquals(String categorySlug) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(categorySlug)) {
                return null;
            }

            return cb.equal(
                    cb.lower(root.join("category", JoinType.LEFT).get("slug")),
                    categorySlug.trim().toLowerCase()
            );
        };
    }

    private static Specification<EducationArticleEntity> searchContains(String search) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(search)) {
                return null;
            }

            String pattern = "%" + search.trim().toLowerCase() + "%";

            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("summary")), pattern),
                    cb.like(cb.lower(root.get("content")), pattern)
            );
        };
    }
}