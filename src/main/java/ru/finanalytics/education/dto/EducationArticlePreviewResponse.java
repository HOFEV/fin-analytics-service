package ru.finanalytics.education.dto;

public record EducationArticlePreviewResponse(
        Long id,
        String title,
        String slug,
        String summary,
        String categoryName
) {
}