package com.hiresignal.recruiter.dto;

import com.hiresignal.recruiter.domain.JobStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTOs for job postings.
 */
public final class JobResponse {

    private JobResponse() {}

    @Value
    @Builder
    public static class Detail {
        UUID id;
        String title;
        String slug;
        String description;
        String requirements;
        String benefits;
        JobStatus status;
        String jobType;
        String remotePolicy;
        String location;
        String primaryDomain;
        List<String> requiredSkills;
        Integer salaryMin;
        Integer salaryMax;
        String salaryCurrency;
        boolean showSalary;
        UUID requiredAssessmentId;
        String companyName;
        String companyLogoUrl;
        int viewCount;
        int applicationCount;
        Instant createdAt;
    }

    @Value
    @Builder
    public static class Summary {
        UUID id;
        String title;
        String slug;
        JobStatus status;
        String companyName;
        String location;
        String jobType;
        Instant createdAt;
    }
}
