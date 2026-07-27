package com.itel.fititel.domain.repository;

import com.itel.fititel.domain.entity.EditionArticle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EditionArticleRepository extends JpaRepository<EditionArticle, Long> {

    List<EditionArticle> findByEditionIdAndDeletedAtIsNullOrderByOrderAsc(Long editionId);

    Optional<EditionArticle> findByIdAndEditionIdAndDeletedAtIsNull(Long id, Long editionId);
}
