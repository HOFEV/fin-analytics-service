package ru.finanalytics.education.dto;

import java.time.LocalDateTime;

public record EducationArticleDetailsResponse(
        Long id,
        String title,
        String slug,
        String summary,
        String content,
        String categoryName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}