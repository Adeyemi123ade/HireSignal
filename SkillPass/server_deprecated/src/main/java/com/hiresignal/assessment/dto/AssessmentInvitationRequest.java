package com.hiresignal.assessment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO for inviting candidates to an assessment.
 */
@Value
@Builder
@Schema(description = "Request to invite a candidate to an assessment")
public class AssessmentInvitationRequest {

    @NotNull
    UUID assessmentId;

    @NotNull
    UUID candidateId;

    String message;

    @Future
    Instant expiresAt;
}
