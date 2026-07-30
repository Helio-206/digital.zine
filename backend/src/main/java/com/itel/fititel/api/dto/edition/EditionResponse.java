package com.itel.fititel.api.dto.edition;

import java.time.LocalDate;

public record EditionResponse(
        Long id,
        String theme,
        String tagline,
        String description,
        Long price,
        int pageCount,
        int number,
        LocalDate releaseDate,
        boolean free,
        boolean published,
        Long magazineId,
        String magazineName,
        String coverUrl
) {
}
