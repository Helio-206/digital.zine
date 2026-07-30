package com.itel.fititel.application.service;

import com.itel.fititel.api.dto.edition.CreateEditionRequest;
import com.itel.fititel.api.dto.edition.EditionResponse;
import com.itel.fititel.api.dto.edition.UpdateEditionRequest;
import com.itel.fititel.application.exception.BusinessRuleException;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.EditionFlipbook;
import com.itel.fititel.domain.entity.FlipbookPage;
import com.itel.fititel.domain.entity.Magazine;
import com.itel.fititel.domain.entity.PageType;
import com.itel.fititel.domain.entity.ProcessingState;
import com.itel.fititel.domain.repository.EditionFlipbookRepository;
import com.itel.fititel.domain.repository.EditionRepository;
import com.itel.fititel.domain.repository.FlipbookPageRepository;
import com.itel.fititel.domain.repository.MagazineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EditionServiceTest {

    @Mock
    private EditionRepository editionRepository;

    @Mock
    private MagazineRepository magazineRepository;

    @Mock
    private ActivityLogService activityLogService;

    @Mock
    private EditionFlipbookRepository editionFlipbookRepository;

    @Mock
    private FlipbookPageRepository flipbookPageRepository;

    @InjectMocks
    private EditionService editionService;

    private Magazine magazine;

    @BeforeEach
    void setUp() {
        magazine = new Magazine();
        magazine.setId(1L);
        magazine.setName("FITITEL");
    }

    private CreateEditionRequest createRequest(boolean free, long price) {
        return new CreateEditionRequest(1L, "Tema", "Lema", "Descricao", price, 5,
                LocalDate.of(2026, 5, 1), free, false);
    }

    @Test
    void create_persistsAndMapsMagazine() {
        when(magazineRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(magazine));
        when(editionRepository.save(any(Edition.class))).thenAnswer(inv -> {
            Edition e = inv.getArgument(0);
            e.setId(10L);
            return e;
        });

        EditionResponse response = editionService.create(createRequest(false, 290000L));

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.magazineId()).isEqualTo(1L);
        assertThat(response.magazineName()).isEqualTo("FITITEL");
        assertThat(response.price()).isEqualTo(290000L);
        assertThat(response.published()).isFalse();
        assertThat(response.coverUrl()).isNull();
    }

    @Test
    void create_shouldThrow_whenMagazineNotFound() {
        when(magazineRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> editionService.create(createRequest(false, 290000L)))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(editionRepository, never()).save(any());
    }

    @Test
    void create_shouldThrow_whenFreeButHasPrice() {
        assertThatThrownBy(() -> editionService.create(createRequest(true, 100L)))
                .isInstanceOf(BusinessRuleException.class);

        verify(editionRepository, never()).save(any());
    }

    @Test
    void create_shouldThrow_whenPaidButNoPrice() {
        assertThatThrownBy(() -> editionService.create(createRequest(false, 0L)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void getById_shouldThrow_whenNotFoundOrSoftDeleted() {
        when(editionRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> editionService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getById_returnsCoverUrl_whenFlipbookReadyWithCapaPage() {
        Edition edition = new Edition();
        edition.setId(10L);
        edition.setMagazine(magazine);
        when(editionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(edition));

        EditionFlipbook flipbook = new EditionFlipbook();
        flipbook.setId(3L);
        flipbook.setProcessingState(ProcessingState.PRONTO);
        when(editionFlipbookRepository.findByEditionId(10L)).thenReturn(Optional.of(flipbook));

        FlipbookPage capa = new FlipbookPage();
        capa.setOrder(1);
        capa.setType(PageType.CAPA);
        when(flipbookPageRepository.findFirstByFlipbookIdAndTypeAndDeletedAtIsNullOrderByOrderAsc(3L, PageType.CAPA))
                .thenReturn(Optional.of(capa));

        EditionResponse response = editionService.getById(10L);

        assertThat(response.coverUrl()).isEqualTo("/api/v1/editions/10/pages/1/image");
    }

    @Test
    void getById_returnsNullCoverUrl_whenFlipbookNotReady() {
        Edition edition = new Edition();
        edition.setId(10L);
        edition.setMagazine(magazine);
        when(editionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(edition));

        EditionFlipbook flipbook = new EditionFlipbook();
        flipbook.setId(3L);
        flipbook.setProcessingState(ProcessingState.PROCESSANDO);
        when(editionFlipbookRepository.findByEditionId(10L)).thenReturn(Optional.of(flipbook));

        EditionResponse response = editionService.getById(10L);

        assertThat(response.coverUrl()).isNull();
    }

    @Test
    void getById_returnsNullCoverUrl_whenNoFlipbookYet() {
        Edition edition = new Edition();
        edition.setId(10L);
        edition.setMagazine(magazine);
        when(editionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(edition));
        when(editionFlipbookRepository.findByEditionId(10L)).thenReturn(Optional.empty());

        EditionResponse response = editionService.getById(10L);

        assertThat(response.coverUrl()).isNull();
    }

    @Test
    void update_shouldReassignMagazineAndFields() {
        Edition edition = new Edition();
        edition.setId(10L);
        edition.setMagazine(magazine);
        Magazine other = new Magazine();
        other.setId(2L);
        other.setName("OUTRA");

        when(editionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(edition));
        when(magazineRepository.findByIdAndDeletedAtIsNull(2L)).thenReturn(Optional.of(other));
        when(editionRepository.save(any(Edition.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateEditionRequest request = new UpdateEditionRequest(2L, "Novo Tema", null, null,
                500L, 6, LocalDate.of(2026, 6, 1), false, true);
        EditionResponse response = editionService.update(10L, request);

        assertThat(response.theme()).isEqualTo("Novo Tema");
        assertThat(response.magazineId()).isEqualTo(2L);
        assertThat(response.magazineName()).isEqualTo("OUTRA");
    }

    @Test
    void delete_shouldSoftDelete() {
        Edition edition = new Edition();
        edition.setId(10L);
        edition.setMagazine(magazine);
        when(editionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(edition));
        when(editionRepository.save(any(Edition.class))).thenAnswer(inv -> inv.getArgument(0));

        editionService.delete(10L);

        assertThat(edition.getDeletedAt()).isNotNull();
        verify(editionRepository).save(edition);
    }

    @Test
    void delete_shouldThrow_whenNotFound() {
        when(editionRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> editionService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(editionRepository, never()).save(any());
    }
}
