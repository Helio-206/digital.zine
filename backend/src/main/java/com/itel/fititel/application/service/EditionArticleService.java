package com.itel.fititel.application.service;

import com.itel.fititel.api.dto.edition.ArticleResponse;
import com.itel.fititel.api.dto.edition.CreateArticleRequest;
import com.itel.fititel.api.dto.edition.UpdateArticleRequest;
import com.itel.fititel.api.mapper.EditionArticleMapper;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.EditionArticle;
import com.itel.fititel.domain.repository.EditionArticleRepository;
import com.itel.fititel.domain.repository.EditionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EditionArticleService {

    private final EditionArticleRepository articleRepository;
    private final EditionRepository editionRepository;

    public EditionArticleService(EditionArticleRepository articleRepository, EditionRepository editionRepository) {
        this.articleRepository = articleRepository;
        this.editionRepository = editionRepository;
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> listArticles(Long editionId) {
        getActiveEditionOrThrow(editionId);
        return articleRepository.findByEditionIdAndDeletedAtIsNullOrderByOrderAsc(editionId)
                .stream()
                .map(EditionArticleMapper::toResponse)
                .toList();
    }

    @Transactional
    public ArticleResponse createArticle(Long editionId, CreateArticleRequest request) {
        Edition edition = getActiveEditionOrThrow(editionId);
        EditionArticle article = new EditionArticle();
        article.setEdition(edition);
        article.setTitle(request.title());
        article.setDescription(request.description());
        article.setPage(request.page());
        article.setOrder(request.order());
        return EditionArticleMapper.toResponse(articleRepository.save(article));
    }

    @Transactional
    public ArticleResponse updateArticle(Long editionId, Long articleId, UpdateArticleRequest request) {
        getActiveEditionOrThrow(editionId);
        EditionArticle article = articleRepository.findByIdAndEditionIdAndDeletedAtIsNull(articleId, editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Artigo", articleId));
        article.setTitle(request.title());
        article.setDescription(request.description());
        article.setPage(request.page());
        article.setOrder(request.order());
        return EditionArticleMapper.toResponse(articleRepository.save(article));
    }

    @Transactional
    public void deleteArticle(Long editionId, Long articleId) {
        getActiveEditionOrThrow(editionId);
        EditionArticle article = articleRepository.findByIdAndEditionIdAndDeletedAtIsNull(articleId, editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Artigo", articleId));
        article.setDeletedAt(LocalDateTime.now());
        articleRepository.save(article);
    }

    private Edition getActiveEditionOrThrow(Long editionId) {
        return editionRepository.findByIdAndDeletedAtIsNull(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Edição", editionId));
    }
}
