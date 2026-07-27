package com.itel.fititel.application.service;

import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.PageType;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class ContentAccessServiceTest {

    private final ContentAccessService service = new ContentAccessService();

    private Edition edition(boolean free) {
        Edition edition = new Edition();
        edition.setFree(free);
        return edition;
    }

    private Authentication admin() {
        return new TestingAuthenticationToken("admin@fititel.ao", "x", "ROLE_ADMIN");
    }

    private Authentication reader() {
        return new TestingAuthenticationToken("leitor@fititel.ao", "x", "ROLE_LEITOR");
    }

    @Test
    void admin_accessesPaidContent() {
        assertThat(service.canAccess(admin(), edition(false), PageType.CONTEUDO)).isTrue();
    }

    @Test
    void freeEdition_allPagesAccessible() {
        assertThat(service.canAccess(reader(), edition(true), PageType.CONTEUDO)).isTrue();
    }

    @Test
    void capaAlwaysAccessible_evenAnonymousOnPaidEdition() {
        assertThat(service.canAccess(null, edition(false), PageType.CAPA)).isTrue();
    }

    @Test
    void paidContent_openWhilePaymentsDeferred() {
        // Payments are deferred (#14): the paywall is inactive, so paid CONTEUDO
        // is currently accessible to everyone. This flips to a payment check later.
        assertThat(service.canAccess(reader(), edition(false), PageType.CONTEUDO)).isTrue();
    }

    @Test
    void assertCanAccess_doesNotThrowWhenAllowed() {
        assertThatCode(() -> service.assertCanAccess(reader(), edition(true), PageType.CONTEUDO))
                .doesNotThrowAnyException();
    }
}
