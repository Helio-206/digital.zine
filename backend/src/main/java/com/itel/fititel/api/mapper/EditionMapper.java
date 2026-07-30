package com.itel.fititel.api.mapper;

import com.itel.fititel.api.dto.edition.EditionResponse;
import com.itel.fititel.domain.entity.Edition;

/**
 * Manual mapper: entity -> response DTO.
 */
public final class EditionMapper {

    private EditionMapper() {
    }

    /** Maps without a cover image (used where the flipbook cover isn't resolved). */
    public static EditionResponse toResponse(Edition edition) {
        return toResponse(edition, null);
    }

    public static EditionResponse toResponse(Edition edition, String coverUrl) {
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
                edition.isPublished(),
                edition.getMagazine() != null ? edition.getMagazine().getId() : null,
                edition.getMagazine() != null ? edition.getMagazine().getName() : null,
                coverUrl
        );
    }
}
