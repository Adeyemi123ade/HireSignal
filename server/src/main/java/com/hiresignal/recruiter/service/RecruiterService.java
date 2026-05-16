package com.hiresignal.recruiter.service;

import com.hiresignal.auth.domain.User;
import com.hiresignal.auth.repository.UserRepository;
import com.hiresignal.candidate.domain.VerificationStatus;
import com.hiresignal.common.exception.HireSignalException;
import com.hiresignal.recruiter.domain.RecruiterProfile;
import com.hiresignal.recruiter.dto.RecruiterOnboardingRequest;
import com.hiresignal.recruiter.repository.RecruiterProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for recruiter profile and onboarding.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecruiterService {

    private final RecruiterProfileRepository recruiterRepository;
    private final UserRepository              userRepository;

    @Transactional
    public void onboardRecruiter(UUID userId, RecruiterOnboardingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));

        RecruiterProfile profile = recruiterRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElse(RecruiterProfile.builder().user(user).build());

        profile.setCompanyName(request.getCompanyName());
        profile.setCompanyWebsite(request.getCompanyWebsite());
        profile.setCompanyDescription(request.getCompanyDescription());
        profile.setCompanySize(request.getCompanySize());
        profile.setIndustry(request.getIndustry());
        profile.setJobTitle(request.getJobTitle());
        profile.setVerificationStatus(VerificationStatus.PENDING);

        recruiterRepository.save(profile);
        log.info("Recruiter {} onboarded for company {}", userId, request.getCompanyName());
    }

    @Transactional(readOnly = true)
    public RecruiterProfile getProfileByUserId(UUID userId) {
        return recruiterRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "RECRUITER_NOT_FOUND", "Recruiter profile not found"));
    }
}
