package com.itel.fititel.api.controller;

import com.itel.fititel.api.dto.edition.EditionResponse;
import com.itel.fititel.api.dto.favorite.FavoriteResponse;
import com.itel.fititel.application.service.FavoriteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public Page<EditionResponse> list(@PageableDefault(size = 20) Pageable pageable,
                                      Authentication authentication) {
        return favoriteService.listFavorites(authentication.getName(), pageable);
    }

    @PostMapping("/{editionId}")
    public ResponseEntity<FavoriteResponse> add(@PathVariable Long editionId,
                                                Authentication authentication) {
        FavoriteResponse response = favoriteService.addFavorite(authentication.getName(), editionId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{editionId}")
    public ResponseEntity<Void> remove(@PathVariable Long editionId,
                                       Authentication authentication) {
        favoriteService.removeFavorite(authentication.getName(), editionId);
        return ResponseEntity.noContent().build();
    }
}
