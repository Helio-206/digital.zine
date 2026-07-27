package com.itel.fititel.api.mapper;

import com.itel.fititel.api.dto.favorite.FavoriteResponse;
import com.itel.fititel.domain.entity.Favorite;

public final class FavoriteMapper {

    private FavoriteMapper() {
    }

    public static FavoriteResponse toResponse(Favorite favorite) {
        return new FavoriteResponse(favorite.getEditionId(), favorite.getCreatedAt());
    }
}
