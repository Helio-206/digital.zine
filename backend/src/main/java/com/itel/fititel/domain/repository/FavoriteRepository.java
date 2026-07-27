package com.itel.fititel.domain.repository;

import com.itel.fititel.domain.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    Page<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    boolean existsByUserIdAndEditionId(Long userId, Long editionId);

    Optional<Favorite> findByUserIdAndEditionId(Long userId, Long editionId);
}
