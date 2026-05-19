package com.hiresignal.recruiter.dto;

import com.hiresignal.recruiter.domain.JobStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

/**
 * Request DTOs for job management.
 */
public final class JobRequest {

    private JobRequest() {}

    @Value
    @Builder
    @Schema(description = "Request to create or update a job posting")
    public static class CreateUpdate {
        @NotBlank @Size(max = 250)
        String title;

        @NotBlank
        String description;

        String requirements;
        String benefits;

        @NotBlank
        String jobType;

        @NotBlank
        String remotePolicy;

        String location;

        String primaryDomain;
        List<String> requiredSkills;

        Integer salaryMin;
        Integer salaryMax;
        String salaryCurrency;
        boolean showSalary;

        UUID requiredAssessmentId;
        JobStatus status;
    }
}
