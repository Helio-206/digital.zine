package com.itel.fititel.application.service;

import com.itel.fititel.api.dto.flipbook.FlipbookResponse;
import com.itel.fititel.api.mapper.FlipbookMapper;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.EditionFlipbook;
import com.itel.fititel.domain.entity.FlipbookPage;
import com.itel.fititel.domain.repository.EditionFlipbookRepository;
import com.itel.fititel.domain.repository.EditionRepository;
import com.itel.fititel.domain.repository.FlipbookPageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FlipbookService {

    private final EditionRepository editionRepository;
    private final EditionFlipbookRepository editionFlipbookRepository;
    private final FlipbookPageRepository flipbookPageRepository;

    public FlipbookService(EditionRepository editionRepository,
                           EditionFlipbookRepository editionFlipbookRepository,
                           FlipbookPageRepository flipbookPageRepository) {
        this.editionRepository = editionRepository;
        this.editionFlipbookRepository = editionFlipbookRepository;
        this.flipbookPageRepository = flipbookPageRepository;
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
}
