package com.itel.fititel.application.service;

import com.itel.fititel.domain.entity.PageType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlipbookProcessingServiceTest {

    @Mock
    private PdfToWebpConverter converter;

    @Mock
    private StorageService storageService;

    @Mock
    private FlipbookPersistenceService persistence;

    @InjectMocks
    private FlipbookProcessingService service;

    @Test
    @SuppressWarnings("unchecked")
    void process_uploadsPagesAndMarksReady() throws Exception {
        File pdf = File.createTempFile("flipbook-test", ".pdf");
        when(converter.toWebpPages(pdf)).thenReturn(List.of(new byte[]{1}, new byte[]{2}, new byte[]{3}));
        when(storageService.save(anyString(), any())).thenAnswer(inv -> "https://cdn/" + inv.getArgument(0));

        service.process(7L, 42L, pdf);

        ArgumentCaptor<List<RenderedPage>> captor = ArgumentCaptor.forClass(List.class);
        verify(persistence).complete(eq(7L), eq(42L), captor.capture());
        List<RenderedPage> pages = captor.getValue();
        assertThat(pages).hasSize(3);
        assertThat(pages.get(0).number()).isEqualTo(1);
        assertThat(pages.get(0).type()).isEqualTo(PageType.CAPA);
        assertThat(pages.get(1).type()).isEqualTo(PageType.CONTEUDO);
        assertThat(pages.get(2).type()).isEqualTo(PageType.CONTEUDO);
        assertThat(pages.get(0).imageUrl()).contains("edicoes/42/pagina-001.webp");
        verify(persistence, never()).markFailed(anyLong());
        assertThat(pdf).doesNotExist();
    }

    @Test
    void process_marksFailedWhenConversionFails() throws Exception {
        File pdf = File.createTempFile("flipbook-test", ".pdf");
        when(converter.toWebpPages(pdf)).thenThrow(new IOException("pdftoppm not found"));

        service.process(7L, 42L, pdf);

        verify(persistence).markFailed(7L);
        verify(persistence, never()).complete(anyLong(), anyLong(), any());
        assertThat(pdf).doesNotExist();
    }

    @Test
    void startProcessing_delegatesToPersistence() {
        when(persistence.startProcessing(42L)).thenReturn(9L);

        assertThat(service.startProcessing(42L)).isEqualTo(9L);
    }
}
