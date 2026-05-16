package com.hiresignal.recruiter.service;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.candidate.repository.CandidateProfileRepository;
import com.hiresignal.common.exception.HireSignalException;
import com.hiresignal.recruiter.domain.ApplicationStatus;
import com.hiresignal.recruiter.domain.JobApplication;
import com.hiresignal.recruiter.domain.JobPosting;
import com.hiresignal.recruiter.dto.ApplicationResponse;
import com.hiresignal.recruiter.mapper.RecruiterMapper;
import com.hiresignal.recruiter.repository.JobApplicationRepository;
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
 * Service for job applications.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository    applicationRepository;
    private final JobPostingRepository        jobRepository;
    private final CandidateProfileRepository  candidateRepository;

    @Transactional
    public void applyForJob(UUID userId, UUID jobId, String coverLetter) {
        CandidateProfile candidate = candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "CANDIDATE_NOT_FOUND", "Candidate profile not found"));

        JobPosting job = jobRepository.findById(jobId)
                .filter(j -> j.getStatus() == com.hiresignal.recruiter.domain.JobStatus.OPEN)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "JOB_NOT_FOUND", "Job not found or not open"));

        if (applicationRepository.existsByJobIdAndCandidateIdAndDeletedAtIsNull(jobId, candidate.getId())) {
            throw new HireSignalException(HttpStatus.CONFLICT, "ALREADY_APPLIED", "You have already applied for this job");
        }

        JobApplication application = JobApplication.builder()
                .job(job)
                .candidate(candidate)
                .status(ApplicationStatus.PENDING)
                .coverLetter(coverLetter)
                .resumeUrl(candidate.getResumeUrl())
                .build();

        applicationRepository.save(application);
        
        job.setApplicationCount(job.getApplicationCount() + 1);
        jobRepository.save(job);
        
        log.info("Candidate {} applied for job {}", userId, jobId);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplicationsForJob(UUID recruiterUserId, UUID jobId) {
        // Verification that recruiter owns the job...
        return applicationRepository.findByJobId(jobId).stream()
                .map(RecruiterMapper::toApplicationResponse)
                .collect(Collectors.toList());
    }
}
