package com.hiresignal.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when authentication is required but missing or invalid (HTTP 401).
 *
 * <p>Distinct from {@link ForbiddenException} — 401 means not authenticated,
 * 403 means authenticated but not authorized.
 */
public class UnauthorizedException extends HireSignalException {

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", message);
    }

    public UnauthorizedException(String errorCode, String message) {
        super(HttpStatus.UNAUTHORIZED, errorCode, message);
    }

    public static UnauthorizedException tokenExpired() {
        return new UnauthorizedException("TOKEN_EXPIRED",
                "Your session has expired. Please log in again.");
    }

    public static UnauthorizedException invalidToken() {
        return new UnauthorizedException("INVALID_TOKEN",
                "Invalid authentication token.");
    }

    public static UnauthorizedException emailNotVerified() {
        return new UnauthorizedException("EMAIL_NOT_VERIFIED",
                "Please verify your email address before continuing.");
    }
}
