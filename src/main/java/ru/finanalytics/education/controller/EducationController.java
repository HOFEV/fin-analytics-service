package ru.finanalytics.education.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.finanalytics.education.dto.EducationArticleDetailsResponse;
import ru.finanalytics.education.dto.EducationArticlePreviewResponse;
import ru.finanalytics.education.service.EducationQueryService;

import java.util.List;

@RestController
@RequestMapping("/api/education/articles")
public class EducationController {

    private final EducationQueryService educationQueryService;

    public EducationController(EducationQueryService educationQueryService) {
        this.educationQueryService = educationQueryService;
    }

    @GetMapping
    public List<EducationArticlePreviewResponse> getAllArticles() {
        return educationQueryService.getAllArticles();
    }

    @GetMapping("/{slug}")
    public EducationArticleDetailsResponse getArticleBySlug(@PathVariable String slug) {
        return educationQueryService.getArticleBySlug(slug);
    }
}