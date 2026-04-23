package ru.finanalytics.education.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.finanalytics.education.entity.EducationCategoryEntity;

public interface EducationCategoryRepository extends JpaRepository<EducationCategoryEntity, Long> {
}