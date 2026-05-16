package com.hiresignal.infrastructure.config;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Provides the current auditor (user identifier) for JPA audit fields.
 *
 * <p>Resolves the authenticated principal's username from the Spring Security context.
 * When no authenticated user is present (e.g., system operations), falls back to "SYSTEM".
 */
@Component("auditorAwareImpl")
@RequiredArgsConstructor
public class AuditorAwareImpl implements AuditorAware<String> {

    private static final String SYSTEM_PRINCIPAL = "SYSTEM";

    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return Optional.of(SYSTEM_PRINCIPAL);
        }

        return Optional.of(authentication.getName());
    }
}
