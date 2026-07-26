package com.itel.fititel.domain.repository;

import com.itel.fititel.domain.entity.EditionTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EditionTagRepository extends JpaRepository<EditionTag, Long> {

    List<EditionTag> findByEditionIdOrderByTagAsc(Long editionId);

    boolean existsByEditionIdAndTag(Long editionId, String tag);

    Optional<EditionTag> findByEditionIdAndTag(Long editionId, String tag);
}
