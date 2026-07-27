package com.itel.fititel.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * A single rendered page of a flipbook. Maps the {@code flipbook_pagina} table.
 * Soft-deleted via {@code removido_em}.
 */
@Entity
@Table(name = "flipbook_pagina")
@Getter
@Setter
@NoArgsConstructor
public class FlipbookPage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_flipbook", nullable = false)
    private EditionFlipbook flipbook;

    /** 1-based page number within the source PDF. Maps the {@code paginas} column. */
    @Column(name = "paginas", nullable = false)
    private int pageNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private PageType type;

    @Column(name = "url_imagem", nullable = false, length = 500)
    private String imageUrl;

    /** Display order in the flipbook (1-based). */
    @Column(name = "ordem", nullable = false)
    private int order;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "atualizado_em")
    private LocalDateTime updatedAt;

    @Column(name = "removido_em")
    private LocalDateTime deletedAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.type == null) {
            this.type = PageType.CONTEUDO;
        }
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
