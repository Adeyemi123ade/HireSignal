package com.hiresignal.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Standardized API error response envelope used by {@link com.hiresignal.common.exception.GlobalExceptionHandler}.
 *
 * <p>All error responses — validation failures, business exceptions, and unexpected errors —
 * must use this structure to guarantee consistent error contracts for API consumers.
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard API error response envelope")
public class ApiErrorResponse {

    @Schema(description = "Always false for error responses", example = "false")
    private final boolean success;

    @Schema(description = "HTTP status code", example = "400")
    private final int status;

    @Schema(description = "Error code identifier for programmatic handling", example = "VALIDATION_FAILED")
    private final String errorCode;

    @Schema(description = "Human-readable error message", example = "Validation failed for one or more fields")
    private final String message;

    @Schema(description = "Request path that generated the error", example = "/api/v1/auth/register")
    private final String path;

    @Schema(description = "Field-level validation errors")
    private final List<FieldError> fieldErrors;

    @Schema(description = "Additional error context")
    private final Map<String, Object> details;

    @Schema(description = "ISO-8601 UTC timestamp", example = "2025-01-01T00:00:00Z")
    private final Instant timestamp;

    // ── Nested Types ─────────────────────────────────────────────────────────

    @Getter
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Field-level validation error")
    public static class FieldError {
        @Schema(description = "Field name that failed validation", example = "email")
        private final String field;

        @Schema(description = "Rejected value", example = "not-an-email")
        private final Object rejectedValue;

        @Schema(description = "Validation constraint message", example = "must be a well-formed email address")
        private final String message;
    }

    // ── Factory Methods ──────────────────────────────────────────────────────

    public static ApiErrorResponse of(int status, String errorCode, String message, String path) {
        return ApiErrorResponse.builder()
                .success(false)
                .status(status)
                .errorCode(errorCode)
                .message(message)
                .path(path)
                .timestamp(Instant.now())
                .build();
    }

    public static ApiErrorResponse withFieldErrors(int status, String errorCode, String message,
                                                    String path, List<FieldError> fieldErrors) {
        return ApiErrorResponse.builder()
                .success(false)
                .status(status)
                .errorCode(errorCode)
                .message(message)
                .path(path)
                .fieldErrors(fieldErrors)
                .timestamp(Instant.now())
                .build();
    }
}
