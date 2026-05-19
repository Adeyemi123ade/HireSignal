package com.hiresignal.recruiter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Value;

/**
 * Request to complete recruiter onboarding.
 */
@Value
@Builder
@Schema(description = "Recruiter onboarding data")
public class RecruiterOnboardingRequest {
    @NotBlank
    String companyName;

    String companyWebsite;
    String companyDescription;
    String companySize;
    String industry;

    @NotBlank
    String jobTitle;
}
