package com.itel.fititel.api.dto.flipbook;

/**
 * A page in the flipbook structure, without the image URL. The frontend builds
 * the image request path from {@code order}; the URL is served by the protected
 * image endpoint (issue #24).
 */
public record FlipbookPageSummary(
        int order,
        String type
) {
}
