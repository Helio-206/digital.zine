package com.itel.fititel.application.service;

import com.itel.fititel.api.dto.edition.EditionResponse;
import com.itel.fititel.api.dto.favorite.FavoriteResponse;
import com.itel.fititel.api.mapper.EditionMapper;
import com.itel.fititel.api.mapper.FavoriteMapper;
import com.itel.fititel.application.exception.ConflictException;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.Favorite;
import com.itel.fititel.domain.repository.EditionRepository;
import com.itel.fititel.domain.repository.FavoriteRepository;
import com.itel.fititel.domain.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final EditionRepository editionRepository;
    private final UserRepository userRepository;

    public FavoriteService(FavoriteRepository favoriteRepository,
                           EditionRepository editionRepository,
                           UserRepository userRepository) {
        this.favoriteRepository = favoriteRepository;
        this.editionRepository = editionRepository;
        this.userRepository = userRepository;
    }

    /**
     * Lists the authenticated reader's favourites, most recent first, as edition
     * summaries. The favourites page drives ordering and paging; the editions are
     * loaded in one batch and joined in memory (soft-deleted editions dropped).
     */
    @Transactional(readOnly = true)
    public Page<EditionResponse> listFavorites(String userEmail, Pageable pageable) {
        Long userId = resolveUserId(userEmail);
        Page<Favorite> favorites = favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);

        List<Long> editionIds = favorites.getContent().stream()
                .map(Favorite::getEditionId)
                .toList();
        Map<Long, Edition> editionsById = editionRepository.findAllByIdInAndDeletedAtIsNull(editionIds).stream()
                .collect(Collectors.toMap(Edition::getId, Function.identity()));

        List<EditionResponse> content = favorites.getContent().stream()
                .map(favorite -> editionsById.get(favorite.getEditionId()))
                .filter(Objects::nonNull)
                .map(EditionMapper::toResponse)
                .toList();

        return new PageImpl<>(content, pageable, favorites.getTotalElements());
    }

    @Transactional
    public FavoriteResponse addFavorite(String userEmail, Long editionId) {
        Long userId = resolveUserId(userEmail);
        editionRepository.findByIdAndDeletedAtIsNull(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Edição", editionId));
        if (favoriteRepository.existsByUserIdAndEditionId(userId, editionId)) {
            throw new ConflictException("Esta edição já está nos seus favoritos.");
        }
        Favorite favorite = Favorite.builder()
                .userId(userId)
                .editionId(editionId)
                .build();
        return FavoriteMapper.toResponse(favoriteRepository.save(favorite));
    }

    @Transactional
    public void removeFavorite(String userEmail, Long editionId) {
        Long userId = resolveUserId(userEmail);
        Favorite favorite = favoriteRepository.findByUserIdAndEditionId(userId, editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Favorito", editionId));
        favoriteRepository.delete(favorite);
    }

    private Long resolveUserId(String email) {
        return userRepository.findByEmailAndDeletedAtIsNull(email)
                .map(user -> user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador", email));
    }
}
