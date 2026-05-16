package com.hiresignal.recruiter.dto;

import com.hiresignal.recruiter.domain.ApplicationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for recruiter view of applications.
 */
@Value
@Builder
@Schema(description = "Summary of a candidate application for recruiters")
public class ApplicationResponse {
    UUID applicationId;
    UUID candidateId;
    String candidateName;
    String candidateHeadline;
    String candidateAvatarUrl;
    ApplicationStatus status;
    BigDecimal assessmentScore;
    BigDecimal trustScore;
    Integer internalRating;
    Instant appliedAt;
}
