package ru.finanalytics.education.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.finanalytics.education.entity.EducationArticleEntity;

import java.util.Optional;

public interface EducationArticleRepository extends JpaRepository<EducationArticleEntity, Long>, JpaSpecificationExecutor<EducationArticleEntity> {

    @Override
    @EntityGraph(attributePaths = "category")
    Page<EducationArticleEntity> findAll(Specification<EducationArticleEntity> spec, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Optional<EducationArticleEntity> findBySlug(String slug);
}