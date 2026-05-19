package com.hiresignal.recruiter.service;

import com.hiresignal.common.exception.HireSignalException;
import com.hiresignal.recruiter.domain.*;
import com.hiresignal.recruiter.repository.InterviewScheduleRepository;
import com.hiresignal.recruiter.repository.JobApplicationRepository;
import com.hiresignal.recruiter.repository.JobOfferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing the hiring pipeline, interviews, and offers.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PipelineManagementService {

    private final JobApplicationRepository    applicationRepository;
    private final InterviewScheduleRepository interviewRepository;
    private final JobOfferRepository          offerRepository;

    @Transactional
    public void updateApplicationStatus(UUID applicationId, ApplicationStatus newStatus) {
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "APPLICATION_NOT_FOUND", "Application not found"));

        log.info("Moving application {} to status {}", applicationId, newStatus);
        application.setStatus(newStatus);
        applicationRepository.save(application);
    }

    @Transactional
    public void scheduleInterview(UUID applicationId, InterviewSchedule request) {
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "APPLICATION_NOT_FOUND", "Application not found"));

        request.setApplication(application);
        request.setStatus(InterviewStatus.SCHEDULED);
        interviewRepository.save(request);

        // Auto-move to INTERVIEWING status
        if (application.getStatus() != ApplicationStatus.INTERVIEWING) {
            application.setStatus(ApplicationStatus.INTERVIEWING);
            applicationRepository.save(application);
        }
    }

    @Transactional
    public void createOffer(UUID applicationId, JobOffer offer) {
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "APPLICATION_NOT_FOUND", "Application not found"));

        offer.setApplication(application);
        offer.setStatus(OfferStatus.DRAFT);
        offerRepository.save(offer);

        // Auto-move to OFFERED status when sent (logic for 'SENT' would be separate)
        application.setStatus(ApplicationStatus.OFFERED);
        applicationRepository.save(application);
    }
}
