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
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * The flipbook generated from an edition's PDF — a 1:1 record with
 * {@link Edition}. Maps the {@code flipbook_edicao} table. Tracks the async
 * processing state; there is no soft delete (the table has no {@code removido_em}).
 */
@Entity
@Table(name = "flipbook_edicao")
@Getter
@Setter
@NoArgsConstructor
public class EditionFlipbook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_edicao", nullable = false, unique = true)
    private Edition edition;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_processamento", nullable = false, length = 20)
    private ProcessingState processingState;

    @Column(name = "gerado_em")
    private LocalDateTime generatedAt;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "atualizado_em")
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.processingState == null) {
            this.processingState = ProcessingState.PROCESSANDO;
        }
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
