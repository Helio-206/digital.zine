package com.itel.fititel.application.service;

import com.itel.fititel.api.dto.edition.ArticleResponse;
import com.itel.fititel.api.dto.edition.CreateArticleRequest;
import com.itel.fititel.api.dto.edition.UpdateArticleRequest;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.EditionArticle;
import com.itel.fititel.domain.repository.EditionArticleRepository;
import com.itel.fititel.domain.repository.EditionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EditionArticleServiceTest {

    @Mock
    private EditionArticleRepository articleRepository;

    @Mock
    private EditionRepository editionRepository;

    @InjectMocks
    private EditionArticleService articleService;

    private Edition edition;

    @BeforeEach
    void setUp() {
        edition = new Edition();
        edition.setId(1L);
    }

    private EditionArticle createArticle(Long id, String title, int page, int order) {
        EditionArticle a = new EditionArticle();
        a.setId(id);
        a.setEdition(edition);
        a.setTitle(title);
        a.setDescription("Desc " + title);
        a.setPage(page);
        a.setOrder(order);
        return a;
    }

    @Test
    void listArticles_returnsOrderedList() {
        when(editionRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(edition));
        when(articleRepository.findByEditionIdAndDeletedAtIsNullOrderByOrderAsc(1L))
                .thenReturn(List.of(createArticle(1L, "Artigo B", 5, 2), createArticle(2L, "Artigo A", 3, 1)));

        List<ArticleResponse> articles = articleService.listArticles(1L);

        assertThat(articles).hasSize(2);
        assertThat(articles.get(0).title()).isEqualTo("Artigo B");
        assertThat(articles.get(1).title()).isEqualTo("Artigo A");
    }

    @Test
    void listArticles_shouldThrow_whenEditionNotFound() {
        when(editionRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.listArticles(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createArticle_persistsAndReturnsResponse() {
        when(editionRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(edition));
        when(articleRepository.save(any(EditionArticle.class))).thenAnswer(inv -> {
            EditionArticle a = inv.getArgument(0);
            a.setId(10L);
            return a;
        });

        CreateArticleRequest request = new CreateArticleRequest("Título", "Descrição", 5, 1);
        ArticleResponse response = articleService.createArticle(1L, request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.title()).isEqualTo("Título");
        assertThat(response.page()).isEqualTo(5);
        assertThat(response.order()).isEqualTo(1);
    }

    @Test
    void createArticle_shouldThrow_whenEditionNotFound() {
        when(editionRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.createArticle(99L, new CreateArticleRequest("T", null, 1, 1)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateArticle_updatesAndReturnsResponse() {
        EditionArticle existing = createArticle(10L, "Antigo", 1, 1);
        when(editionRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(edition));
        when(articleRepository.findByIdAndEditionIdAndDeletedAtIsNull(10L, 1L)).thenReturn(Optional.of(existing));
        when(articleRepository.save(any(EditionArticle.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateArticleRequest request = new UpdateArticleRequest("Novo Título", "Nova Desc", 10, 3);
        ArticleResponse response = articleService.updateArticle(1L, 10L, request);

        assertThat(response.title()).isEqualTo("Novo Título");
        assertThat(response.description()).isEqualTo("Nova Desc");
        assertThat(response.page()).isEqualTo(10);
        assertThat(response.order()).isEqualTo(3);
    }

    @Test
    void updateArticle_shouldThrow_whenArticleNotFound() {
        when(editionRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(edition));
        when(articleRepository.findByIdAndEditionIdAndDeletedAtIsNull(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.updateArticle(1L, 99L, new UpdateArticleRequest("T", null, 1, 1)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateArticle_shouldThrow_whenEditionNotFound() {
        when(editionRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.updateArticle(99L, 1L, new UpdateArticleRequest("T", null, 1, 1)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteArticle_softDeletes() {
        EditionArticle article = createArticle(10L, "Remover", 1, 1);
        when(editionRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(edition));
        when(articleRepository.findByIdAndEditionIdAndDeletedAtIsNull(10L, 1L)).thenReturn(Optional.of(article));
        when(articleRepository.save(any(EditionArticle.class))).thenAnswer(inv -> inv.getArgument(0));

        articleService.deleteArticle(1L, 10L);

        assertThat(article.getDeletedAt()).isNotNull();
        verify(articleRepository).save(article);
    }

    @Test
    void deleteArticle_shouldThrow_whenArticleNotFound() {
        when(editionRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(edition));
        when(articleRepository.findByIdAndEditionIdAndDeletedAtIsNull(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.deleteArticle(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteArticle_shouldThrow_whenEditionNotFound() {
        when(editionRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.deleteArticle(99L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
