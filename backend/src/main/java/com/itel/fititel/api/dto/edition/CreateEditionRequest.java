package com.itel.fititel.api.dto.edition;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateEditionRequest(
        @NotNull Long magazineId,
        @NotBlank(message = "Theme is required") @Size(max = 150) String theme,
        @Size(max = 200) String tagline,
        String description,
        @NotNull @PositiveOrZero(message = "Price cannot be negative") Long price,
        @NotNull @Positive(message = "Edition number must be greater than 0") Integer number,
        @NotNull LocalDate releaseDate,
        boolean free,
        boolean published
) {
}
