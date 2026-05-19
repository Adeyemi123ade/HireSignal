package com.hiresignal.common.util;

import lombok.experimental.UtilityClass;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

/**
 * Security context utility for accessing the current authenticated principal.
 *
 * <p>Provides convenient, null-safe access to authenticated user details
 * from anywhere in the application without injecting SecurityContextHolder.
 */
@UtilityClass
public class AuthUtil {

    /**
     * Returns the authenticated user's username (email) from the Security context.
     */
    public static Optional<String> getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getPrincipal())) {
            return Optional.empty();
        }
        return Optional.of(auth.getName());
    }

    /**
     * Returns the current username, throwing if not authenticated.
     */
    public static String requireCurrentUsername() {
        return getCurrentUsername()
                .orElseThrow(() -> new IllegalStateException("No authenticated principal in security context"));
    }

    /**
     * Returns the current user's UUID from the authentication principal name.
     * Assumes username is stored as a UUID string.
     */
    public static Optional<UUID> getCurrentUserId() {
        return getCurrentUsername().map(UuidUtil::parseOrNull);
    }

    /**
     * Returns {@code true} if the current request is authenticated.
     */
    public static boolean isAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal());
    }

    /**
     * Returns {@code true} if the current principal has the given role.
     */
    public static boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(roleWithPrefix));
    }
}
