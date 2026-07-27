package com.itel.fititel.domain.entity;

/**
 * Type of a flipbook page. Stored in {@code flipbook_pagina.tipo} as its name.
 * {@code CAPA} pages are always accessible; {@code CONTEUDO} pages are gated by
 * payment (handled later, by the content-access service). Domain values are
 * kept in Portuguese to match the database CHECK constraint.
 */
public enum PageType {
    CAPA,
    CONTEUDO
}
