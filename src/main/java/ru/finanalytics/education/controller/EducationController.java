package ru.finanalytics.education.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import ru.finanalytics.common.api.PageResponse;
import ru.finanalytics.common.util.PageableUtils;
import ru.finanalytics.education.dto.EducationArticleDetailsResponse;
import ru.finanalytics.education.dto.EducationArticlePreviewResponse;
import ru.finanalytics.education.dto.EducationArticleSearchCriteria;
import ru.finanalytics.education.service.EducationQueryService;

import java.util.Set;

@RestController
@RequestMapping("/api/education/articles")
public class EducationController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "title",
            "createdAt",
            "updatedAt"
    );

    private final EducationQueryService educationQueryService;

    public EducationController(EducationQueryService educationQueryService) {
        this.educationQueryService = educationQueryService;
    }

    @GetMapping
    public PageResponse<EducationArticlePreviewResponse> getArticles(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        EducationArticleSearchCriteria criteria = new EducationArticleSearchCriteria(
                category,
                search
        );

        Pageable safePageable = PageableUtils.sanitize(
                pageable,
                ALLOWED_SORT_FIELDS,
                Sort.by(Sort.Direction.ASC, "id")
        );

        return educationQueryService.searchArticles(criteria, safePageable);
    }

    @GetMapping("/{slug}")
    public EducationArticleDetailsResponse getArticleBySlug(@PathVariable String slug) {
        return educationQueryService.getArticleBySlug(slug);
    }
}