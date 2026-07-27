package com.itel.fititel.application.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The R2 (prod) backend is a stub for now: the bean must exist so the prod
 * profile loads, but every operation is unsupported until implemented.
 */
class CloudflareR2StorageServiceTest {

    private final CloudflareR2StorageService service = new CloudflareR2StorageService();

    @Test
    void save_isNotImplemented() {
        assertThatThrownBy(() -> service.save("edicoes/1/pagina-001.webp", new byte[]{1, 2, 3}))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void read_isNotImplemented() {
        assertThatThrownBy(() -> service.read("edicoes/1/pagina-001.webp"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
