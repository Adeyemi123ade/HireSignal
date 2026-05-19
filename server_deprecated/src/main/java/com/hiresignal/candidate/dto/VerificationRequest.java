package com.hiresignal.candidate.dto;

import com.hiresignal.candidate.domain.GovernmentIdType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Value;

/**
 * Request DTOs for identity verification submission.
 */
public final class VerificationRequest {

    private VerificationRequest() {}

    /**
     * Initial verification submission with government ID metadata.
     * Document files are uploaded as multipart separately via dedicated endpoints.
     */
    @Value
    @Builder
    @Schema(description = "Government ID details for identity verification")
    public static class SubmitVerification {

        @NotNull(message = "Government ID type is required")
        @Schema(description = "Type of government-issued ID", example = "PASSPORT")
        GovernmentIdType govIdType;

        @NotBlank(message = "ID number is required")
        @Size(max = 100, message = "ID number is too long")
        @Schema(description = "ID document number (encrypted before storage)", example = "AB1234567")
        String govIdNumber;

        @NotBlank(message = "Issuing country is required")
        @Size(max = 100)
        @Schema(description = "Country that issued the ID", example = "United Arab Emirates")
        String govIdCountry;

        @Schema(description = "ID expiry date (ISO-8601 date)", example = "2028-05-01")
        String govIdExpiryDate;  // Parsed to LocalDate by service
    }

    /**
     * Admin review decision for a pending verification.
     */
    @Value
    @Builder
    @Schema(description = "Admin review decision for a verification request")
    public static class ReviewDecision {

        @NotNull(message = "Decision is required")
        @Pattern(regexp = "^(APPROVE|REJECT)$", message = "Decision must be APPROVE or REJECT")
        @Schema(description = "Admin's decision", example = "APPROVE")
        String decision;

        @Size(max = 1000)
        @Schema(description = "Rejection reason (required when decision is REJECT)")
        String rejectionReason;
    }
}
