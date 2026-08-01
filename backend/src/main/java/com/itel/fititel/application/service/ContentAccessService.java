package com.itel.fititel.application.service;

import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.PageType;
import com.itel.fititel.domain.entity.PaymentStatus;
import com.itel.fititel.domain.repository.PaymentRepository;
import com.itel.fititel.domain.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Decides whether a caller may view a given flipbook page. Encapsulates the
 * content-access rule so both the image endpoint and (later) other consumers
 * share one policy.
 *
 * <p>Rules: ADMIN sees everything; a free edition is fully open; a {@code CAPA}
 * page is always a teaser; a {@code CONTEUDO} page of a paid edition requires
 * paid access.
 */
@Service
public class ContentAccessService {

    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    public ContentAccessService(UserRepository userRepository, PaymentRepository paymentRepository) {
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }

    public boolean canAccess(Authentication authentication, Edition edition, PageType pageType) {
        if (isAdmin(authentication)) {
            return true;
        }
        if (edition.isFree()) {
            return true;
        }
        if (pageType == PageType.CAPA) {
            return true;
        }
        return hasPaidAccess(authentication, edition);
    }

    public void assertCanAccess(Authentication authentication, Edition edition, PageType pageType) {
        if (!canAccess(authentication, edition, pageType)) {
            throw new AccessDeniedException("Sem acesso a esta página.");
        }
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    /**
     * Whether the caller has paid access to this (paid) edition's content.
     *
     * Only a persisted, confirmed payment grants access. Unknown, anonymous or
     * soft-deleted users fail closed.
     */
    private boolean hasPaidAccess(Authentication authentication, Edition edition) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return userRepository.findByEmailAndDeletedAtIsNull(authentication.getName())
                .map(user -> paymentRepository.existsByUserIdAndEditionIdAndStatus(
                        user.getId(), edition.getId(), PaymentStatus.PAGO))
                .orElse(false);
    }
}
