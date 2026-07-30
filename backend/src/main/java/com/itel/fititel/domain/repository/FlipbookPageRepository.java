package com.itel.fititel.domain.repository;

import com.itel.fititel.domain.entity.FlipbookPage;
import com.itel.fititel.domain.entity.PageType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FlipbookPageRepository extends JpaRepository<FlipbookPage, Long> {

    /** Active pages of a flipbook, in display order. */
    List<FlipbookPage> findByFlipbookIdAndDeletedAtIsNullOrderByOrderAsc(Long flipbookId);

    /** A single active page by its display order within a flipbook. */
    Optional<FlipbookPage> findByFlipbookIdAndOrderAndDeletedAtIsNull(Long flipbookId, int order);

    /** The first active page of a given type (e.g. the cover), in display order. */
    Optional<FlipbookPage> findFirstByFlipbookIdAndTypeAndDeletedAtIsNullOrderByOrderAsc(
            Long flipbookId, PageType type);

    /** Removes every page of a flipbook (used to rebuild on re-upload). */
    void deleteByFlipbookId(Long flipbookId);
}
