package com.itel.fititel.domain.entity;

/**
 * Flipbook processing lifecycle. Stored in
 * {@code flipbook_edicao.estado_processamento} as its name. Domain values are
 * kept in Portuguese to match the database CHECK constraint.
 */
public enum ProcessingState {
    PROCESSANDO,
    PRONTO,
    FALHOU
}
