package com.itel.fititel.domain.repository;

import com.itel.fititel.domain.entity.EditionFlipbook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EditionFlipbookRepository extends JpaRepository<EditionFlipbook, Long> {

    Optional<EditionFlipbook> findByEditionId(Long editionId);
}
