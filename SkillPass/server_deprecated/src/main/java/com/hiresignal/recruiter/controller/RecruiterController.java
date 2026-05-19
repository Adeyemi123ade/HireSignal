package com.hiresignal.recruiter.controller;

import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.common.response.ApiResponse;
import com.hiresignal.recruiter.dto.RecruiterOnboardingRequest;
import com.hiresignal.recruiter.service.RecruiterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for recruiter profile and onboarding.
 */
@RestController
@RequestMapping("/api/v1/recruiters")
@RequiredArgsConstructor
@Tag(name = "Recruiter Profile", description = "Endpoints for recruiter onboarding and profile management")
@SecurityRequirement(name = "bearerAuth")
public class RecruiterController {

    private final RecruiterService recruiterService;

    @PostMapping("/onboarding")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Complete recruiter onboarding and company details")
    public ResponseEntity<ApiResponse<Void>> onboard(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RecruiterOnboardingRequest request) {
        recruiterService.onboardRecruiter(principal.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Recruiter onboarding completed", null));
    }
}
