package com.hiresignal.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/**
 * Standardized API success response envelope used across all endpoints.
 *
 * <p>Every controller method must return {@code ApiResponse<T>} to ensure
 * uniform response contracts for front-end consumers.
 *
 * @param <T> the response payload type
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard API success response envelope")
public class ApiResponse<T> {

    @Schema(description = "Whether the request was successful", example = "true")
    private final boolean success;

    @Schema(description = "Human-readable message describing the outcome", example = "Operation completed successfully")
    private final String message;

    @Schema(description = "Response payload")
    private final T data;

    @Schema(description = "Response metadata (pagination, totals, etc.)")
    private final Object meta;

    @Schema(description = "ISO-8601 UTC timestamp of the response", example = "2025-01-01T00:00:00Z")
    private final Instant timestamp;

    // ── Factory Methods ──────────────────────────────────────────────────────

    /**
     * Success response with payload.
     */
    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message("Request processed successfully")
                .data(data)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Success response with custom message and payload.
     */
    public static <T> ApiResponse<T> ok(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Success response with payload and pagination metadata.
     */
    public static <T> ApiResponse<T> ok(String message, T data, Object meta) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .meta(meta)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Success response with no payload (e.g., DELETE operations).
     */
    public static ApiResponse<Void> noContent(String message) {
        return ApiResponse.<Void>builder()
                .success(true)
                .message(message)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Created response (201) with payload.
     */
    public static <T> ApiResponse<T> created(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }
}
