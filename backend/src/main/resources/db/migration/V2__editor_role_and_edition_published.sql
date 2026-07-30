-- ---------------------------------------------------------------------------
-- utilizador.role: allow 'EDITOR' alongside 'LEITOR' / 'ADMIN'
-- ---------------------------------------------------------------------------
ALTER TABLE utilizador DROP CONSTRAINT utilizador_role_check;
ALTER TABLE utilizador ADD CONSTRAINT utilizador_role_check
    CHECK (role IN ('LEITOR', 'ADMIN', 'EDITOR'));

-- ---------------------------------------------------------------------------
-- edicao.publicado: draft/published flag for the admin publishing workflow.
-- Existing rows default to false (draft) so nothing already in the catalog
-- becomes unexpectedly public on migration.
-- ---------------------------------------------------------------------------
ALTER TABLE edicao ADD COLUMN publicado BOOLEAN NOT NULL DEFAULT FALSE;
