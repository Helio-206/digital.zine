package com.itel.fititel.application.service;

import com.itel.fititel.api.dto.flipbook.FlipbookResponse;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.EditionFlipbook;
import com.itel.fititel.domain.entity.FlipbookPage;
import com.itel.fititel.domain.entity.PageType;
import com.itel.fititel.domain.entity.ProcessingState;
import com.itel.fititel.domain.repository.EditionFlipbookRepository;
import com.itel.fititel.domain.repository.EditionRepository;
import com.itel.fititel.domain.repository.FlipbookPageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlipbookServiceTest {

    private static final Long EDITION_ID = 7L;
    private static final Long FLIPBOOK_ID = 3L;

    @Mock
    private EditionRepository editionRepository;

    @Mock
    private EditionFlipbookRepository editionFlipbookRepository;

    @Mock
    private FlipbookPageRepository flipbookPageRepository;

    @InjectMocks
    private FlipbookService flipbookService;

    private Edition edition() {
        Edition edition = new Edition();
        edition.setId(EDITION_ID);
        return edition;
    }

    private EditionFlipbook flipbook(ProcessingState state) {
        EditionFlipbook flipbook = new EditionFlipbook();
        flipbook.setId(FLIPBOOK_ID);
        flipbook.setProcessingState(state);
        flipbook.setGeneratedAt(LocalDateTime.now());
        return flipbook;
    }

    private FlipbookPage page(int order, PageType type) {
        FlipbookPage page = new FlipbookPage();
        page.setPageNumber(order);
        page.setOrder(order);
        page.setType(type);
        page.setImageUrl("edicoes/7/pagina-%03d.webp".formatted(order));
        return page;
    }

    @Test
    void getByEdition_returnsStateAndPagesWithoutImageUrls() {
        when(editionRepository.findByIdAndDeletedAtIsNull(EDITION_ID)).thenReturn(Optional.of(edition()));
        when(editionFlipbookRepository.findByEditionId(EDITION_ID))
                .thenReturn(Optional.of(flipbook(ProcessingState.PRONTO)));
        when(flipbookPageRepository.findByFlipbookIdAndDeletedAtIsNullOrderByOrderAsc(FLIPBOOK_ID))
                .thenReturn(List.of(page(1, PageType.CAPA), page(2, PageType.CONTEUDO)));

        FlipbookResponse response = flipbookService.getByEdition(EDITION_ID);

        assertThat(response.processingState()).isEqualTo("PRONTO");
        assertThat(response.pages()).hasSize(2);
        assertThat(response.pages().get(0).order()).isEqualTo(1);
        assertThat(response.pages().get(0).type()).isEqualTo("CAPA");
        assertThat(response.pages().get(1).type()).isEqualTo("CONTEUDO");
    }

    @Test
    void getByEdition_throwsWhenEditionMissing() {
        when(editionRepository.findByIdAndDeletedAtIsNull(EDITION_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> flipbookService.getByEdition(EDITION_ID))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(editionFlipbookRepository, never()).findByEditionId(anyLong());
    }

    @Test
    void getByEdition_throwsWhenFlipbookNotGenerated() {
        when(editionRepository.findByIdAndDeletedAtIsNull(EDITION_ID)).thenReturn(Optional.of(edition()));
        when(editionFlipbookRepository.findByEditionId(EDITION_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> flipbookService.getByEdition(EDITION_ID))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(flipbookPageRepository, never())
                .findByFlipbookIdAndDeletedAtIsNullOrderByOrderAsc(any());
    }
}
