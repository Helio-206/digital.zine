package com.itel.fititel.api.dto.edition;

public record ArticleResponse(
        Long id,
        String title,
        String description,
        int page,
        int order
) {
}
