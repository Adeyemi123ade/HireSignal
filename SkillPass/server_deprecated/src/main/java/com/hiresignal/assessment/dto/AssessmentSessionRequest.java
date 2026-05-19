package com.hiresignal.assessment.dto;

import com.hiresignal.assessment.domain.IntegrityEventType;
import com.hiresignal.assessment.domain.SessionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * DTOs for active assessment sessions and responses.
 */
public final class AssessmentSessionRequest {

    private AssessmentSessionRequest() {}

    @Value
    @Builder
    @Schema(description = "Payload to save a question response")
    public static class SaveResponse {
        @Schema(description = "ID of the question being answered")
        UUID questionId;

        @Schema(description = "Selected option ID (for MCQ)")
        UUID selectedOptionId;

        @Schema(description = "Text answer (for technical/behavioral)")
        String textResponse;

        @Schema(description = "Time spent on this question in seconds")
        int timeSpentSeconds;

        @Schema(description = "Is this an auto-save or final save")
        boolean autoSave;
    }

    @Value
    @Builder
    @Schema(description = "Payload to log an integrity event")
    public static class LogIntegrityEvent {
        IntegrityEventType eventType;
        String severity;
        Integer questionIndex;
        String metadata;
    }

    @Value
    @Builder
    @Schema(description = "Initial session configuration")
    public static class StartSession {
        String browserFingerprint;
        String userAgent;
        String ipAddress;
    }
}
