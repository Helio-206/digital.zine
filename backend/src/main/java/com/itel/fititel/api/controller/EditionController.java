package com.itel.fititel.api.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itel.fititel.api.dto.edition.CreateEditionRequest;
import com.itel.fititel.api.dto.edition.EditionResponse;
import com.itel.fititel.api.dto.edition.UpdateEditionRequest;
import com.itel.fititel.application.service.EditionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/editions")
public class EditionController {

    private final EditionService editionService;

    public EditionController(EditionService editionService) {
        this.editionService = editionService;
    }

    @GetMapping
    public Page<EditionResponse> list(
            @RequestParam(required = false) Long magazineId,
            @RequestParam(required = false) Boolean free,
            @RequestParam(required = false) Integer year,
            @PageableDefault(size = 10) Pageable pageable) {
        return editionService.list(magazineId, free, year, pageable);
    }

    @GetMapping("/{id}")
    public EditionResponse getById(@PathVariable Long id) {
        return editionService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EditionResponse> create(@Valid @RequestBody CreateEditionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(editionService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EditionResponse update(@PathVariable Long id, @Valid @RequestBody UpdateEditionRequest request) {
        return editionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        editionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
