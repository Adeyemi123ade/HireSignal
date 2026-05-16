package com.hiresignal.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a rate limit threshold is exceeded (HTTP 429 Too Many Requests).
 *
 * <p>Used by {@link com.hiresignal.infrastructure.ratelimit.RateLimiterService}
 * to signal that the caller must back off.
 */
public class RateLimitExceededException extends HireSignalException {

    public RateLimitExceededException() {
        super(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMIT_EXCEEDED",
                "Too many requests. Please slow down and try again shortly.");
    }

    public RateLimitExceededException(String message) {
        super(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMIT_EXCEEDED", message);
    }

    public static RateLimitExceededException forAuthLogin() {
        return new RateLimitExceededException(
                "Too many login attempts. Please wait a minute before trying again.");
    }

    public static RateLimitExceededException forPasswordReset() {
        return new RateLimitExceededException(
                "Too many password reset requests. Please wait before requesting another.");
    }
}
