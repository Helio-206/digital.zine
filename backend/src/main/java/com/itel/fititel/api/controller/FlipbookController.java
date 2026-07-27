package com.itel.fititel.api.controller;

import com.itel.fititel.api.dto.flipbook.FlipbookResponse;
import com.itel.fititel.application.service.FlipbookService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/editions/{editionId}/flipbook")
public class FlipbookController {

    private final FlipbookService flipbookService;

    public FlipbookController(FlipbookService flipbookService) {
        this.flipbookService = flipbookService;
    }

    @GetMapping
    public FlipbookResponse get(@PathVariable Long editionId) {
        return flipbookService.getByEdition(editionId);
    }
}
