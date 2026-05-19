package com.hiresignal.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/**
 * Standardized response for long-running async operations.
 *
 * <p>Used when an operation is accepted but not yet complete
 * (e.g., video upload, AI report generation, background assessment scoring).
 *
 * <p>The {@code trackingId} can be used to poll a status endpoint.
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Async operation accepted response")
public class AsyncResponse {

    @Schema(description = "Unique tracking ID for polling the operation status")
    private final String trackingId;

    @Schema(description = "Status of the operation", example = "ACCEPTED")
    private final String status;

    @Schema(description = "Human-readable message", example = "Your video is being processed")
    private final String message;

    @Schema(description = "URL to poll for status updates", example = "/api/v1/jobs/status/abc-123")
    private final String statusUrl;

    @Schema(description = "Estimated processing time in seconds", example = "30")
    private final Integer estimatedSeconds;

    @Schema(description = "Submission timestamp")
    private final Instant submittedAt;

    public static AsyncResponse accepted(String trackingId, String message, String statusUrl) {
        return AsyncResponse.builder()
                .trackingId(trackingId)
                .status("ACCEPTED")
                .message(message)
                .statusUrl(statusUrl)
                .submittedAt(Instant.now())
                .build();
    }

    public static AsyncResponse accepted(String trackingId, String message,
                                          String statusUrl, int estimatedSeconds) {
        return AsyncResponse.builder()
                .trackingId(trackingId)
                .status("ACCEPTED")
                .message(message)
                .statusUrl(statusUrl)
                .estimatedSeconds(estimatedSeconds)
                .submittedAt(Instant.now())
                .build();
    }
}
