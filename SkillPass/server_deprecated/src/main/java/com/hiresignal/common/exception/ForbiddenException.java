package com.hiresignal.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when an authenticated principal attempts to access a resource
 * they do not have permission for (HTTP 403).
 *
 * <p>Distinct from {@link UnauthorizedException} — 403 means authenticated but
 * not authorized for the specific action.
 */
public class ForbiddenException extends HireSignalException {

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, "FORBIDDEN", message);
    }

    public ForbiddenException(String errorCode, String message) {
        super(HttpStatus.FORBIDDEN, errorCode, message);
    }

    public static ForbiddenException insufficientRole(String requiredRole) {
        return new ForbiddenException("INSUFFICIENT_ROLE",
                "This action requires the '%s' role.".formatted(requiredRole));
    }

    public static ForbiddenException resourceOwnership() {
        return new ForbiddenException("RESOURCE_OWNERSHIP",
                "You do not have permission to access or modify this resource.");
    }

    public static ForbiddenException adminOnly() {
        return new ForbiddenException("ADMIN_ONLY",
                "This action is restricted to platform administrators.");
    }
}
