package com.hiresignal.recruiter.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hiresignal.assessment.repository.AssessmentRepository;
import com.hiresignal.common.exception.HireSignalException;
import com.hiresignal.recruiter.domain.JobPosting;
import com.hiresignal.recruiter.domain.JobStatus;
import com.hiresignal.recruiter.domain.RecruiterProfile;
import com.hiresignal.recruiter.dto.JobRequest;
import com.hiresignal.recruiter.dto.JobResponse;
import com.hiresignal.recruiter.mapper.RecruiterMapper;
import com.hiresignal.recruiter.repository.JobPostingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for job posting lifecycle management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobManagementService {

    private final JobPostingRepository jobRepository;
    private final RecruiterService     recruiterService;
    private final AssessmentRepository assessmentRepository;
    private final ObjectMapper         objectMapper;

    @Transactional
    public JobResponse.Detail createJob(UUID userId, JobRequest.CreateUpdate request) {
        RecruiterProfile recruiter = recruiterService.getProfileByUserId(userId);

        JobPosting job = JobPosting.builder()
                .recruiter(recruiter)
                .title(request.getTitle())
                .slug(generateSlug(request.getTitle()))
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .benefits(request.getBenefits())
                .status(request.getStatus() != null ? request.getStatus() : JobStatus.DRAFT)
                .jobType(request.getJobType())
                .remotePolicy(request.getRemotePolicy())
                .location(request.getLocation())
                .primaryDomain(request.getPrimaryDomain())
                .requiredSkills(serializeSkills(request.getRequiredSkills()))
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .salaryCurrency(request.getSalaryCurrency())
                .showSalary(request.isShowSalary())
                .build();

        if (request.getRequiredAssessmentId() != null) {
            job.setRequiredAssessment(assessmentRepository.findById(request.getRequiredAssessmentId())
                    .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "ASSESSMENT_NOT_FOUND", "Assessment not found")));
        }

        JobPosting saved = jobRepository.save(job);
        log.info("Job created: {} by recruiter {}", saved.getTitle(), recruiter.getId());
        return RecruiterMapper.toJobDetail(saved);
    }

    @Transactional(readOnly = true)
    public List<JobResponse.Summary> getMyJobs(UUID userId) {
        RecruiterProfile recruiter = recruiterService.getProfileByUserId(userId);
        return jobRepository.findByRecruiterId(recruiter.getId()).stream()
                .map(RecruiterMapper::toJobSummary)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public JobResponse.Detail getJobDetail(String slug) {
        JobPosting job = jobRepository.findBySlugAndDeletedAtIsNull(slug)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "JOB_NOT_FOUND", "Job not found"));
        return RecruiterMapper.toJobDetail(job);
    }

    private String generateSlug(String title) {
        return title.toLowerCase().replaceAll("[^a-z0-9]+", "-") + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String serializeSkills(List<String> skills) {
        if (skills == null) return "[]";
        try {
            return objectMapper.writeValueAsString(skills);
        } catch (Exception e) {
            return "[]";
        }
    }
}
