package com.itel.fititel.api.dto.flipbook;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Processing state and page structure of an edition's flipbook. Deliberately
 * carries no image URLs — those are served (and access-controlled) per page.
 */
public record FlipbookResponse(
        String processingState,
        LocalDateTime generatedAt,
        List<FlipbookPageSummary> pages
) {
}
