package com.itel.fititel.application.service;

import com.itel.fititel.domain.entity.Edition;
import com.itel.fititel.domain.entity.PageType;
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
     * <p>TODO(#14): payments are deferred, so the paywall is currently INACTIVE
     * and paid content is granted to everyone. When the payment domain lands,
     * replace this with a check for a {@code PAGO} payment for this user+edition.
     */
    private boolean hasPaidAccess(Authentication authentication, Edition edition) {
        return true;
    }
}
