package com.itel.fititel.api.controller;

import com.itel.fititel.api.dto.edition.AddTagRequest;
import com.itel.fititel.api.dto.edition.ArticleResponse;
import com.itel.fititel.api.dto.edition.CreateArticleRequest;
import com.itel.fititel.api.dto.edition.CreateEditionRequest;
import com.itel.fititel.api.dto.edition.EditionResponse;
import com.itel.fititel.api.dto.edition.TagsResponse;
import com.itel.fititel.api.dto.edition.UpdateArticleRequest;
import com.itel.fititel.api.dto.edition.UpdateEditionRequest;
import com.itel.fititel.application.service.EditionArticleService;
import com.itel.fititel.application.service.EditionService;
import com.itel.fititel.application.service.EditionTagService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/editions")
public class EditionController {

    private final EditionService editionService;
    private final EditionTagService tagService;
    private final EditionArticleService articleService;

    public EditionController(EditionService editionService, EditionTagService tagService,
                             EditionArticleService articleService) {
        this.editionService = editionService;
        this.tagService = tagService;
        this.articleService = articleService;
    }

    @GetMapping
    public Page<EditionResponse> list(
            @RequestParam(required = false) Long magazineId,
            @RequestParam(required = false) Boolean free,
            @RequestParam(required = false) Integer year,
            @PageableDefault(size = 10) Pageable pageable, Authentication authentication) {
        return editionService.listVisible(magazineId, free, year, pageable, authentication);
    }

    @GetMapping("/{id}")
    public EditionResponse getById(@PathVariable Long id, Authentication authentication) {
        return editionService.getVisibleById(id, authentication);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public ResponseEntity<EditionResponse> create(@Valid @RequestBody CreateEditionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(editionService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public EditionResponse update(@PathVariable Long id, @Valid @RequestBody UpdateEditionRequest request) {
        return editionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        editionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/tags")
    public TagsResponse listTags(@PathVariable Long id) {
        return tagService.listTags(id);
    }

    @PostMapping("/{id}/tags")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public ResponseEntity<TagsResponse> addTag(@PathVariable Long id, @Valid @RequestBody AddTagRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tagService.addTag(id, request.tag()));
    }

    @DeleteMapping("/{id}/tags/{tag}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public ResponseEntity<Void> removeTag(@PathVariable Long id, @PathVariable String tag) {
        tagService.removeTag(id, tag);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/articles")
    public List<ArticleResponse> listArticles(@PathVariable Long id) {
        return articleService.listArticles(id);
    }

    @PostMapping("/{id}/articles")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public ResponseEntity<ArticleResponse> createArticle(@PathVariable Long id,
                                                         @Valid @RequestBody CreateArticleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(articleService.createArticle(id, request));
    }

    @PutMapping("/{id}/articles/{articleId}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public ArticleResponse updateArticle(@PathVariable Long id, @PathVariable Long articleId,
                                         @Valid @RequestBody UpdateArticleRequest request) {
        return articleService.updateArticle(id, articleId, request);
    }

    @DeleteMapping("/{id}/articles/{articleId}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public ResponseEntity<Void> deleteArticle(@PathVariable Long id, @PathVariable Long articleId) {
        articleService.deleteArticle(id, articleId);
        return ResponseEntity.noContent().build();
    }
}
