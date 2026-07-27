package com.itel.fititel.application.service;

import com.itel.fititel.api.dto.flipbook.FlipbookPageSummary;
import com.itel.fititel.api.dto.flipbook.FlipbookResponse;
import com.itel.fititel.api.mapper.FlipbookMapper;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.EditionFlipbook;
import com.itel.fititel.domain.entity.FlipbookPage;
import com.itel.fititel.domain.entity.PageType;
import com.itel.fititel.domain.repository.EditionFlipbookRepository;
import com.itel.fititel.domain.repository.EditionRepository;
import com.itel.fititel.domain.repository.FlipbookPageRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FlipbookService {

    private final EditionRepository editionRepository;
    private final EditionFlipbookRepository editionFlipbookRepository;
    private final FlipbookPageRepository flipbookPageRepository;
    private final ContentAccessService contentAccessService;

    public FlipbookService(EditionRepository editionRepository,
                           EditionFlipbookRepository editionFlipbookRepository,
                           FlipbookPageRepository flipbookPageRepository,
                           ContentAccessService contentAccessService) {
        this.editionRepository = editionRepository;
        this.editionFlipbookRepository = editionFlipbookRepository;
        this.flipbookPageRepository = flipbookPageRepository;
        this.contentAccessService = contentAccessService;
    }

    /**
     * Returns the flipbook's processing state and page structure for an edition.
     * 404 if the edition does not exist (or is soft-deleted), or if no flipbook
     * has been generated for it yet.
     */
    @Transactional(readOnly = true)
    public FlipbookResponse getByEdition(Long editionId) {
        editionRepository.findByIdAndDeletedAtIsNull(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Edição", editionId));

        EditionFlipbook flipbook = editionFlipbookRepository.findByEditionId(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Flipbook", editionId));

        List<FlipbookPage> pages =
                flipbookPageRepository.findByFlipbookIdAndDeletedAtIsNullOrderByOrderAsc(flipbook.getId());

        return FlipbookMapper.toResponse(flipbook, pages);
    }

    /**
     * Resolves the object-storage key of a page's image after enforcing access
     * control. 404 if the edition, flipbook, or page does not exist; 403 if the
     * caller may not view the page. Kept free of storage I/O so no DB connection
     * is held while the image is fetched.
     */
    @Transactional(readOnly = true)
    public String resolveImageKey(Long editionId, int order, Authentication authentication) {
        PageContext context = loadPageContext(editionId, order);
        contentAccessService.assertCanAccess(authentication, context.edition(), context.page().getType());
        // Same key convention the processing pipeline writes with.
        return "edicoes/%d/pagina-%03d.webp".formatted(editionId, context.page().getPageNumber());
    }

    /** Toggles a page's type between CAPA and CONTEUDO (ADMIN operation). */
    @Transactional
    public FlipbookPageSummary updatePageType(Long editionId, int order, PageType type) {
        PageContext context = loadPageContext(editionId, order);
        FlipbookPage page = context.page();
        page.setType(type);
        flipbookPageRepository.save(page);
        return new FlipbookPageSummary(page.getOrder(), page.getType().name());
    }

    private PageContext loadPageContext(Long editionId, int order) {
        Edition edition = editionRepository.findByIdAndDeletedAtIsNull(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Edição", editionId));
        EditionFlipbook flipbook = editionFlipbookRepository.findByEditionId(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Flipbook", editionId));
        FlipbookPage page = flipbookPageRepository
                .findByFlipbookIdAndOrderAndDeletedAtIsNull(flipbook.getId(), order)
                .orElseThrow(() -> new ResourceNotFoundException("Página", order));
        return new PageContext(edition, page);
    }

    private record PageContext(Edition edition, FlipbookPage page) {
    }
}
