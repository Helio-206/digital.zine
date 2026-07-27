package com.itel.fititel.api.dto.flipbook;

import com.itel.fititel.domain.entity.PageType;
import jakarta.validation.constraints.NotNull;

/**
 * Body of PATCH .../pages/{order}: sets a page's type (CAPA or CONTEUDO).
 */
public record UpdatePageTypeRequest(
        @NotNull PageType type
) {
}
