package com.itel.fititel.api.dto.flipbook;

/**
 * Returned (202 Accepted) when a PDF is accepted for flipbook processing. The
 * client polls {@code GET /editions/{id}/flipbook} for the evolving state.
 */
public record FlipbookUploadResponse(
        Long flipbookId,
        String processingState
) {
}
