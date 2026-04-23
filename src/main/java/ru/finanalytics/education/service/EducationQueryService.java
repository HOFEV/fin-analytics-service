package ru.finanalytics.education.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.finanalytics.common.api.PageResponse;
import ru.finanalytics.common.exception.ResourceNotFoundException;
import ru.finanalytics.education.dto.EducationArticleDetailsResponse;
import ru.finanalytics.education.dto.EducationArticlePreviewResponse;
import ru.finanalytics.education.dto.EducationArticleSearchCriteria;
import ru.finanalytics.education.entity.EducationArticleEntity;
import ru.finanalytics.education.repository.EducationArticleRepository;
import ru.finanalytics.education.repository.EducationArticleSpecifications;

@Service
public class EducationQueryService {

    private final EducationArticleRepository educationArticleRepository;

    public EducationQueryService(EducationArticleRepository educationArticleRepository) {
        this.educationArticleRepository = educationArticleRepository;
    }

    public PageResponse<EducationArticlePreviewResponse> searchArticles(
            EducationArticleSearchCriteria criteria,
            Pageable pageable
    ) {
        Page<EducationArticlePreviewResponse> page = educationArticleRepository
                .findAll(EducationArticleSpecifications.withFilters(criteria), pageable)
                .map(this::toPreviewResponse);

        return PageResponse.from(page);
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