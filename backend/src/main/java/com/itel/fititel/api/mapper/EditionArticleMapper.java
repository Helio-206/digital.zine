package com.itel.fititel.api.mapper;

import com.itel.fititel.api.dto.edition.ArticleResponse;
import com.itel.fititel.domain.entity.EditionArticle;

public final class EditionArticleMapper {

    private EditionArticleMapper() {
    }

    public static ArticleResponse toResponse(EditionArticle article) {
        return new ArticleResponse(
                article.getId(),
                article.getTitle(),
                article.getDescription(),
                article.getPage(),
                article.getOrder()
        );
    }
}
