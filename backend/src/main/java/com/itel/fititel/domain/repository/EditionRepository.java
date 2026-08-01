package com.itel.fititel.domain.repository;

import com.itel.fititel.domain.entity.Edition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EditionRepository extends JpaRepository<Edition, Long> {

    Optional<Edition> findByIdAndDeletedAtIsNull(Long id);

    List<Edition> findAllByIdInAndDeletedAtIsNull(List<Long> ids);

    /**
     * Paginated listing of active editions with optional filters. A null filter
     * is ignored. Year is applied as a release-date range by the service.
     */
    @Query("""
            SELECT e FROM Edition e
            WHERE e.deletedAt IS NULL
              AND (:magazineId IS NULL OR e.magazine.id = :magazineId)
              AND (:free IS NULL OR e.free = :free)
              AND (:startOfYear IS NULL OR e.releaseDate >= :startOfYear)
              AND (:endOfYear IS NULL OR e.releaseDate <= :endOfYear)
            """)
    Page<Edition> search(@Param("magazineId") Long magazineId,
                         @Param("free") Boolean free,
                         @Param("startOfYear") LocalDate startOfYear,
                         @Param("endOfYear") LocalDate endOfYear,
                         Pageable pageable);

    @Query("""
            SELECT e FROM Edition e
            WHERE e.deletedAt IS NULL AND e.published = true
              AND (:magazineId IS NULL OR e.magazine.id = :magazineId)
              AND (:free IS NULL OR e.free = :free)
              AND (:startOfYear IS NULL OR e.releaseDate >= :startOfYear)
              AND (:endOfYear IS NULL OR e.releaseDate <= :endOfYear)
            """)
    Page<Edition> searchPublished(@Param("magazineId") Long magazineId,
                                  @Param("free") Boolean free,
                                  @Param("startOfYear") LocalDate startOfYear,
                                  @Param("endOfYear") LocalDate endOfYear,
                                  Pageable pageable);

    Optional<Edition> findByIdAndPublishedTrueAndDeletedAtIsNull(Long id);
}
