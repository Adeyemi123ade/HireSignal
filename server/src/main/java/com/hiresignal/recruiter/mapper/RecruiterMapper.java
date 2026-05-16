package com.hiresignal.recruiter.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hiresignal.recruiter.domain.JobApplication;
import com.hiresignal.recruiter.domain.JobPosting;
import com.hiresignal.recruiter.dto.ApplicationResponse;
import com.hiresignal.recruiter.dto.JobResponse;
import lombok.experimental.UtilityClass;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for recruiter and job entities.
 */
@UtilityClass
public class RecruiterMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static JobResponse.Detail toJobDetail(JobPosting job) {
        return JobResponse.Detail.builder()
                .id(job.getId())
                .title(job.getTitle())
                .slug(job.getSlug())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .benefits(job.getBenefits())
                .status(job.getStatus())
                .jobType(job.getJobType())
                .remotePolicy(job.getRemotePolicy())
                .location(job.getLocation())
                .primaryDomain(job.getPrimaryDomain())
                .requiredSkills(parseJsonList(job.getRequiredSkills()))
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .salaryCurrency(job.getSalaryCurrency())
                .showSalary(job.isShowSalary())
                .requiredAssessmentId(job.getRequiredAssessment() != null ? job.getRequiredAssessment().getId() : null)
                .companyName(job.getRecruiter().getCompanyName())
                .companyLogoUrl(job.getRecruiter().getCompanyLogoUrl())
                .viewCount(job.getViewCount())
                .applicationCount(job.getApplicationCount())
                .createdAt(job.getCreatedAt())
                .build();
    }

    public static JobResponse.Summary toJobSummary(JobPosting job) {
        return JobResponse.Summary.builder()
                .id(job.getId())
                .title(job.getTitle())
                .slug(job.getSlug())
                .status(job.getStatus())
                .companyName(job.getRecruiter().getCompanyName())
                .location(job.getLocation())
                .jobType(job.getJobType())
                .createdAt(job.getCreatedAt())
                .build();
    }

    public static ApplicationResponse toApplicationResponse(JobApplication app) {
        return ApplicationResponse.builder()
                .applicationId(app.getId())
                .candidateId(app.getCandidate().getId())
                .candidateName(app.getCandidate().getUser().getFullName())
                .candidateHeadline(app.getCandidate().getHeadline())
                .candidateAvatarUrl(app.getCandidate().getUser().getAvatarUrl())
                .status(app.getStatus())
                .assessmentScore(app.getAssessmentScore())
                .appliedAt(app.getCreatedAt())
                .internalRating(app.getInternalRating())
                .build();
    }

    private static List<String> parseJsonList(String json) {
        if (json == null || json.isEmpty()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
