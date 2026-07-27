package com.itel.fititel.application.service;

import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.EditionFlipbook;
import com.itel.fititel.domain.entity.FlipbookPage;
import com.itel.fititel.domain.entity.ProcessingState;
import com.itel.fititel.domain.repository.EditionFlipbookRepository;
import com.itel.fititel.domain.repository.EditionRepository;
import com.itel.fititel.domain.repository.FlipbookPageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Transactional database operations for flipbook processing, kept separate from
 * the async orchestration so each unit of work commits in its own transaction —
 * in particular, a {@code FALHOU} update must survive a failed run rather than
 * roll back with it.
 */
@Service
public class FlipbookPersistenceService {

    private final EditionRepository editionRepository;
    private final EditionFlipbookRepository editionFlipbookRepository;
    private final FlipbookPageRepository flipbookPageRepository;

    public FlipbookPersistenceService(EditionRepository editionRepository,
                                      EditionFlipbookRepository editionFlipbookRepository,
                                      FlipbookPageRepository flipbookPageRepository) {
        this.editionRepository = editionRepository;
        this.editionFlipbookRepository = editionFlipbookRepository;
        this.flipbookPageRepository = flipbookPageRepository;
    }

    /**
     * Marks an edition's flipbook as {@code PROCESSANDO}, creating the record on
     * first upload and clearing any previously generated pages on re-upload.
     *
     * @return the flipbook id
     * @throws ResourceNotFoundException if the edition does not exist
     */
    @Transactional
    public Long startProcessing(Long editionId) {
        Edition edition = editionRepository.findByIdAndDeletedAtIsNull(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Edição", editionId));

        EditionFlipbook flipbook = editionFlipbookRepository.findByEditionId(editionId)
                .orElseGet(() -> {
                    EditionFlipbook created = new EditionFlipbook();
                    created.setEdition(edition);
                    return created;
                });
        if (flipbook.getId() != null) {
            flipbookPageRepository.deleteByFlipbookId(flipbook.getId());
        }
        flipbook.setProcessingState(ProcessingState.PROCESSANDO);
        flipbook.setGeneratedAt(null);
        return editionFlipbookRepository.save(flipbook).getId();
    }

    /**
     * Persists the rendered pages, updates the edition's page count, and marks
     * the flipbook {@code PRONTO}.
     */
    @Transactional
    public void complete(Long flipbookId, Long editionId, List<RenderedPage> pages) {
        EditionFlipbook flipbook = editionFlipbookRepository.findById(flipbookId)
                .orElseThrow(() -> new ResourceNotFoundException("Flipbook", flipbookId));

        for (RenderedPage rendered : pages) {
            FlipbookPage page = new FlipbookPage();
            page.setFlipbook(flipbook);
            page.setPageNumber(rendered.number());
            page.setType(rendered.type());
            page.setImageUrl(rendered.imageUrl());
            page.setOrder(rendered.number());
            flipbookPageRepository.save(page);
        }

        Edition edition = editionRepository.findByIdAndDeletedAtIsNull(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Edição", editionId));
        edition.setPageCount(pages.size());
        editionRepository.save(edition);

        flipbook.setProcessingState(ProcessingState.PRONTO);
        flipbook.setGeneratedAt(LocalDateTime.now());
        editionFlipbookRepository.save(flipbook);
    }

    /** Marks the flipbook {@code FALHOU} in its own transaction. */
    @Transactional
    public void markFailed(Long flipbookId) {
        editionFlipbookRepository.findById(flipbookId).ifPresent(flipbook -> {
            flipbook.setProcessingState(ProcessingState.FALHOU);
            editionFlipbookRepository.save(flipbook);
        });
    }
}
