package com.itel.fititel.api.dto.edition;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record UpdateArticleRequest(
        @NotBlank @Size(max = 200) String title,
        String description,
        @NotNull @Positive Integer page,
        @NotNull @PositiveOrZero Integer order
) {
}
