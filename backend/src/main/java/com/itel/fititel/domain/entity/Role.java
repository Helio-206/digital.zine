package com.itel.fititel.domain.entity;

/**
 * User role. Stored in the {@code utilizador.role} column as its name
 * ('LEITOR', 'ADMIN' or 'EDITOR').
 *
 * <p>{@code EDITOR} has the same write access as {@code ADMIN} over edition
 * content (editions, tags, articles, flipbook) but not over magazines. It is
 * not yet scoped to the editions assigned via {@code editor_edicao} — that
 * table has no entity/repository or assignment endpoint yet, so scoping every
 * editor down to zero assigned editions would make the role unusable. Revisit
 * once assignment exists (see technical-decisions.md #16).
 */
public enum Role {
    LEITOR,
    ADMIN,
    EDITOR
}
