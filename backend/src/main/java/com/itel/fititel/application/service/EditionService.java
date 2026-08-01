package com.itel.fititel.application.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;

import com.itel.fititel.api.dto.edition.CreateEditionRequest;
import com.itel.fititel.api.dto.edition.EditionResponse;
import com.itel.fititel.api.dto.edition.UpdateEditionRequest;
import com.itel.fititel.api.mapper.EditionMapper;
import com.itel.fititel.application.exception.BusinessRuleException;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.Magazine;
import com.itel.fititel.domain.entity.PageType;
import com.itel.fititel.domain.entity.ProcessingState;
import com.itel.fititel.domain.repository.EditionFlipbookRepository;
import com.itel.fititel.domain.repository.EditionRepository;
import com.itel.fititel.domain.repository.FlipbookPageRepository;
import com.itel.fititel.domain.repository.MagazineRepository;

@Service
public class EditionService {

    private static final String TARGET = "edicao";

    private final EditionRepository editionRepository;
    private final MagazineRepository magazineRepository;
    private final ActivityLogService activityLogService;
    private final EditionFlipbookRepository editionFlipbookRepository;
    private final FlipbookPageRepository flipbookPageRepository;

    public EditionService(EditionRepository editionRepository, MagazineRepository magazineRepository,
                          ActivityLogService activityLogService,
                          EditionFlipbookRepository editionFlipbookRepository,
                          FlipbookPageRepository flipbookPageRepository) {
        this.editionRepository = editionRepository;
        this.magazineRepository = magazineRepository;
        this.activityLogService = activityLogService;
        this.editionFlipbookRepository = editionFlipbookRepository;
        this.flipbookPageRepository = flipbookPageRepository;
    }

    @Transactional
    public EditionResponse create(CreateEditionRequest request) {
        validateFreePrice(request.free(), request.price());
        Edition edition = new Edition();
        edition.setMagazine(getMagazine(request.magazineId()));
        apply(edition, request.theme(), request.tagline(), request.description(),
                request.price(), request.number(), request.releaseDate(), request.free(), request.published());
        Edition saved = editionRepository.save(edition);
        activityLogService.record("criou", TARGET, saved.getId());
        return EditionMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<EditionResponse> list(Long magazineId, Boolean free, Integer year, Pageable pageable) {
        LocalDate startOfYear = year != null ? LocalDate.of(year, 1, 1) : null;
        LocalDate endOfYear = year != null ? LocalDate.of(year, 12, 31) : null;
        return editionRepository.search(magazineId, free, startOfYear, endOfYear, pageable)
                .map(edition -> EditionMapper.toResponse(edition, resolveCoverUrl(edition.getId())));
    }

    @Transactional(readOnly = true)
    public Page<EditionResponse> listVisible(Long magazineId, Boolean free, Integer year, Pageable pageable,
                                             Authentication authentication) {
        if (isContentManager(authentication)) {
            return list(magazineId, free, year, pageable);
        }
        LocalDate startOfYear = year != null ? LocalDate.of(year, 1, 1) : null;
        LocalDate endOfYear = year != null ? LocalDate.of(year, 12, 31) : null;
        return editionRepository.searchPublished(magazineId, free, startOfYear, endOfYear, pageable)
                .map(edition -> EditionMapper.toResponse(edition, resolveCoverUrl(edition.getId())));
    }

    @Transactional(readOnly = true)
    public EditionResponse getById(Long id) {
        Edition edition = getActiveOrThrow(id);
        return EditionMapper.toResponse(edition, resolveCoverUrl(id));
    }

    @Transactional(readOnly = true)
    public EditionResponse getVisibleById(Long id, Authentication authentication) {
        Edition edition = isContentManager(authentication)
                ? getActiveOrThrow(id)
                : editionRepository.findByIdAndPublishedTrueAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Edição", id));
        return EditionMapper.toResponse(edition, resolveCoverUrl(id));
    }

    @Transactional
    public EditionResponse update(Long id, UpdateEditionRequest request) {
        validateFreePrice(request.free(), request.price());
        Edition edition = getActiveOrThrow(id);
        edition.setMagazine(getMagazine(request.magazineId()));
        apply(edition, request.theme(), request.tagline(), request.description(),
                request.price(), request.number(), request.releaseDate(), request.free(), request.published());
        Edition saved = editionRepository.save(edition);
        activityLogService.record("editou", TARGET, saved.getId());
        return EditionMapper.toResponse(saved);
    }

    /**
     * Resolves the cover image URL from the edition's flipbook CAPA page, if the
     * flipbook has finished processing and has one. Null otherwise (no flipbook
     * yet, still processing, failed, or no CAPA page).
     *
     * <p>One extra query pair per edition (flipbook lookup + CAPA page lookup);
     * acceptable at this catalog's expected volume. Revisit with a batch query
     * if list sizes grow significantly.
     */
    private String resolveCoverUrl(Long editionId) {
        return editionFlipbookRepository.findByEditionId(editionId)
                .filter(flipbook -> flipbook.getProcessingState() == ProcessingState.PRONTO)
                .flatMap(flipbook -> findCapaImageUrl(flipbook.getId(), editionId))
                .orElse(null);
    }

    private Optional<String> findCapaImageUrl(Long flipbookId, Long editionId) {
        return flipbookPageRepository
                .findFirstByFlipbookIdAndTypeAndDeletedAtIsNullOrderByOrderAsc(flipbookId, PageType.CAPA)
                .map(page -> "/api/v1/editions/%d/pages/%d/image".formatted(editionId, page.getOrder()));
    }

    @Transactional
    public void delete(Long id) {
        Edition edition = getActiveOrThrow(id);
        edition.setDeletedAt(LocalDateTime.now());
        editionRepository.save(edition);
        activityLogService.record("removeu", TARGET, edition.getId());
    }

    private void apply(Edition edition, String theme, String tagline, String description,
                       Long price, Integer number, LocalDate releaseDate, boolean free, boolean published) {
        edition.setTheme(theme);
        edition.setTagline(tagline);
        edition.setDescription(description);
        edition.setPrice(price);
        edition.setNumber(number);
        edition.setReleaseDate(releaseDate);
        edition.setFree(free);
        edition.setPublished(published);
    }

    private void validateFreePrice(boolean free, Long price) {
        long value = price == null ? 0L : price;
        if (free && value > 0) {
            throw new BusinessRuleException("Uma edição gratuita não pode ter preço.");
        }
        if (!free && value == 0) {
            throw new BusinessRuleException("Uma edição paga tem de ter um preço maior que zero.");
        }
    }

    private Magazine getMagazine(Long magazineId) {
        return magazineRepository.findByIdAndDeletedAtIsNull(magazineId)
                .orElseThrow(() -> new ResourceNotFoundException("Revista", magazineId));
    }

    private Edition getActiveOrThrow(Long id) {
        return editionRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Edição", id));
    }

    private boolean isContentManager(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream().anyMatch(authority ->
                "ROLE_ADMIN".equals(authority.getAuthority()) || "ROLE_EDITOR".equals(authority.getAuthority()));
    }
}
