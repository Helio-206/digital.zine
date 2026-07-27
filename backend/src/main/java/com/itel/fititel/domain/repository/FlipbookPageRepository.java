package com.itel.fititel.domain.repository;

import com.itel.fititel.domain.entity.FlipbookPage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlipbookPageRepository extends JpaRepository<FlipbookPage, Long> {

    /** Active pages of a flipbook, in display order. */
    List<FlipbookPage> findByFlipbookIdAndDeletedAtIsNullOrderByOrderAsc(Long flipbookId);

    /** Removes every page of a flipbook (used to rebuild on re-upload). */
    void deleteByFlipbookId(Long flipbookId);
}
