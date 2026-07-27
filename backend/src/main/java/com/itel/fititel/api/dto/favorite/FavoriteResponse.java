package com.itel.fititel.api.dto.favorite;

import java.time.LocalDateTime;

/**
 * Returned when marking an edition as favourite.
 */
public record FavoriteResponse(
        Long editionId,
        LocalDateTime createdAt
) {
}
