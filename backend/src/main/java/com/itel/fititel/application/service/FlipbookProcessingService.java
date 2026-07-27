package com.itel.fititel.application.service;

import com.itel.fititel.domain.entity.PageType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Orchestrates flipbook generation from an uploaded PDF: convert to WebP, upload
 * each page, then persist. The heavy work runs asynchronously so the upload
 * request returns immediately. Transactional database work is delegated to
 * {@link FlipbookPersistenceService}; storage and conversion happen outside any
 * transaction (no DB connection is held during network/CPU work).
 */
@Service
public class FlipbookProcessingService {

    private static final Logger log = LoggerFactory.getLogger(FlipbookProcessingService.class);

    private final PdfToWebpConverter converter;
    private final StorageService storageService;
    private final FlipbookPersistenceService persistence;

    public FlipbookProcessingService(PdfToWebpConverter converter,
                                     StorageService storageService,
                                     FlipbookPersistenceService persistence) {
        this.converter = converter;
        this.storageService = storageService;
        this.persistence = persistence;
    }

    /**
     * Registers the flipbook as {@code PROCESSANDO} synchronously (so the caller
     * gets a 404 for a missing edition and the id for its 202 response), before
     * the async conversion begins.
     */
    public Long startProcessing(Long editionId) {
        return persistence.startProcessing(editionId);
    }

    /**
     * Converts the PDF, uploads each page, and persists the result. Runs on a
     * separate thread; the temp PDF is always deleted when done.
     */
    @Async
    public void process(Long flipbookId, Long editionId, File pdf) {
        try {
            List<byte[]> webpPages = converter.toWebpPages(pdf);
            List<RenderedPage> rendered = new ArrayList<>(webpPages.size());
            for (int i = 0; i < webpPages.size(); i++) {
                int number = i + 1;
                String key = "edicoes/%d/pagina-%03d.webp".formatted(editionId, number);
                String url = storageService.save(key, webpPages.get(i));
                PageType type = (number == 1) ? PageType.CAPA : PageType.CONTEUDO;
                rendered.add(new RenderedPage(number, type, url));
            }
            persistence.complete(flipbookId, editionId, rendered);
            log.info("Flipbook ready for edition {} ({} pages)", editionId, rendered.size());
        } catch (Exception e) {
            log.error("Flipbook processing failed for edition {}", editionId, e);
            persistence.markFailed(flipbookId);
        } finally {
            if (pdf.exists() && !pdf.delete()) {
                log.warn("Could not delete temp PDF {}", pdf.getAbsolutePath());
            }
        }
    }
}
