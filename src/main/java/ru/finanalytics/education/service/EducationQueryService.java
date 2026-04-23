package ru.finanalytics.education.service;

import org.springframework.stereotype.Service;
import ru.finanalytics.common.exception.ResourceNotFoundException;
import ru.finanalytics.education.dto.EducationArticleDetailsResponse;
import ru.finanalytics.education.dto.EducationArticlePreviewResponse;
import ru.finanalytics.education.entity.EducationArticleEntity;
import ru.finanalytics.education.repository.EducationArticleRepository;

import java.util.List;

@Service
public class EducationQueryService {

    private final EducationArticleRepository educationArticleRepository;

    public EducationQueryService(EducationArticleRepository educationArticleRepository) {
        this.educationArticleRepository = educationArticleRepository;
    }

    public List<EducationArticlePreviewResponse> getAllArticles() {
        return educationArticleRepository.findAllByOrderByIdAsc()
                .stream()
                .map(this::toPreviewResponse)
                .toList();
    }

    public EducationArticleDetailsResponse getArticleBySlug(String slug) {
        EducationArticleEntity article = educationArticleRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Article with slug=" + slug + " not found"));

        return toDetailsResponse(article);
    }

    private EducationArticlePreviewResponse toPreviewResponse(EducationArticleEntity article) {
        return new EducationArticlePreviewResponse(
                article.getId(),
                article.getTitle(),
                article.getSlug(),
                article.getSummary(),
                article.getCategory() != null ? article.getCategory().getName() : null
        );
    }

    private EducationArticleDetailsResponse toDetailsResponse(EducationArticleEntity article) {
        return new EducationArticleDetailsResponse(
                article.getId(),
                article.getTitle(),
                article.getSlug(),
                article.getSummary(),
                article.getContent(),
                article.getCategory() != null ? article.getCategory().getName() : null,
                article.getCreatedAt(),
                article.getUpdatedAt()
        );
    }
}