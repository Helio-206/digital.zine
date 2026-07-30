package com.itel.fititel.api.controller;

import com.itel.fititel.api.dto.flipbook.FlipbookPageSummary;
import com.itel.fititel.api.dto.flipbook.UpdatePageTypeRequest;
import com.itel.fititel.application.service.FlipbookService;
import com.itel.fititel.application.service.StorageService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

/**
 * Serves flipbook page images (access-controlled) and lets an ADMIN toggle a
 * page's type.
 */
@RestController
@RequestMapping("/api/v1/editions/{editionId}/pages")
public class FlipbookPageController {

    private static final MediaType WEBP = MediaType.valueOf("image/webp");

    private final FlipbookService flipbookService;
    private final StorageService storageService;

    public FlipbookPageController(FlipbookService flipbookService, StorageService storageService) {
        this.flipbookService = flipbookService;
        this.storageService = storageService;
    }

    @GetMapping("/{order}/image")
    public ResponseEntity<byte[]> image(@PathVariable Long editionId,
                                        @PathVariable int order,
                                        Authentication authentication) {
        String key = flipbookService.resolveImageKey(editionId, order, authentication);
        byte[] image = storageService.read(key);
        return ResponseEntity.ok()
                .contentType(WEBP)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePrivate())
                .body(image);
    }

    @PatchMapping("/{order}")
    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    public FlipbookPageSummary updateType(@PathVariable Long editionId,
                                          @PathVariable int order,
                                          @Valid @RequestBody UpdatePageTypeRequest request) {
        return flipbookService.updatePageType(editionId, order, request.type());
    }
}
