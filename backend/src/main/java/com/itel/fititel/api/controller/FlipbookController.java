package com.itel.fititel.api.controller;

import com.itel.fititel.api.dto.flipbook.FlipbookResponse;
import com.itel.fititel.api.dto.flipbook.FlipbookUploadResponse;
import com.itel.fititel.application.exception.BusinessRuleException;
import com.itel.fititel.application.service.FlipbookProcessingService;
import com.itel.fititel.application.service.FlipbookService;
import com.itel.fititel.domain.entity.ProcessingState;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/api/v1/editions/{editionId}/flipbook")
public class FlipbookController {

    private final FlipbookService flipbookService;
    private final FlipbookProcessingService flipbookProcessingService;

    public FlipbookController(FlipbookService flipbookService,
                             FlipbookProcessingService flipbookProcessingService) {
        this.flipbookService = flipbookService;
        this.flipbookProcessingService = flipbookProcessingService;
    }

    @GetMapping
    public FlipbookResponse get(@PathVariable Long editionId) {
        return flipbookService.getByEdition(editionId);
    }

    /**
     * Uploads a PDF and kicks off asynchronous flipbook generation (ADMIN only).
     * Returns 202 immediately; the client polls the GET endpoint for the state.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public ResponseEntity<FlipbookUploadResponse> upload(@PathVariable Long editionId,
                                                         @RequestParam("pdf") MultipartFile pdf) throws IOException {
        if (pdf.isEmpty()) {
            throw new BusinessRuleException("O ficheiro PDF é obrigatório.");
        }

        Long flipbookId = flipbookProcessingService.startProcessing(editionId);

        File temp = File.createTempFile("flipbook-" + editionId + "-", ".pdf");
        pdf.transferTo(temp);
        flipbookProcessingService.process(flipbookId, editionId, temp);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new FlipbookUploadResponse(flipbookId, ProcessingState.PROCESSANDO.name()));
    }
}
