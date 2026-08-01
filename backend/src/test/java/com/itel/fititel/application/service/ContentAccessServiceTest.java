package com.itel.fititel.application.service;

import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.PageType;
import com.itel.fititel.domain.entity.PaymentStatus;
import com.itel.fititel.domain.entity.User;
import com.itel.fititel.domain.repository.PaymentRepository;
import com.itel.fititel.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContentAccessServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PaymentRepository paymentRepository;

    private ContentAccessService service;

    @BeforeEach
    void setUp() {
        service = new ContentAccessService(userRepository, paymentRepository);
    }

    private Edition edition(boolean free) {
        Edition edition = new Edition();
        edition.setId(7L);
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
    void paidContent_isDeniedWithoutConfirmedPayment() {
        assertThat(service.canAccess(reader(), edition(false), PageType.CONTEUDO)).isFalse();
    }

    @Test
    void paidContent_requiresConfirmedPaymentForAuthenticatedReader() {
        User user = new User();
        user.setId(42L);
        when(userRepository.findByEmailAndDeletedAtIsNull("leitor@fititel.ao")).thenReturn(Optional.of(user));
        when(paymentRepository.existsByUserIdAndEditionIdAndStatus(42L, 7L, PaymentStatus.PAGO)).thenReturn(true);

        assertThat(service.canAccess(reader(), edition(false), PageType.CONTEUDO)).isTrue();
    }

    @Test
    void assertCanAccess_doesNotThrowWhenAllowed() {
        assertThatCode(() -> service.assertCanAccess(reader(), edition(true), PageType.CONTEUDO))
                .doesNotThrowAnyException();
    }
}
