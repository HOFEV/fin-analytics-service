package ru.finanalytics.education.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.finanalytics.education.entity.EducationArticleEntity;

import java.util.List;
import java.util.Optional;

public interface EducationArticleRepository extends JpaRepository<EducationArticleEntity, Long> {

    @EntityGraph(attributePaths = "category")
    List<EducationArticleEntity> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "category")
    Optional<EducationArticleEntity> findBySlug(String slug);
}