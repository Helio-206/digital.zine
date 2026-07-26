package com.itel.fititel.api.mapper;

import com.itel.fititel.api.dto.edition.EditionResponse;
import com.itel.fititel.domain.entity.Edition;

/**
 * Manual mapper: entity -> response DTO.
 */
public final class EditionMapper {

    private EditionMapper() {
    }

    public static EditionResponse toResponse(Edition edition) {
        return new EditionResponse(
                edition.getId(),
                edition.getTheme(),
                edition.getTagline(),
                edition.getDescription(),
                edition.getPrice(),
                edition.getPageCount(),
                edition.getNumber(),
                edition.getReleaseDate(),
                edition.isFree(),
                edition.getMagazine() != null ? edition.getMagazine().getId() : null,
                edition.getMagazine() != null ? edition.getMagazine().getName() : null,
                // coverUrl is served from the flipbook CAPA page once the flipbook exists (issue #14+)
                null
        );
    }
}
