package com.hiresignal.candidate.controller;

import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.candidate.dto.CandidateResponse;
import com.hiresignal.candidate.dto.OnboardingRequest;
import com.hiresignal.candidate.service.CandidateOnboardingService;
import com.hiresignal.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for the candidate onboarding multi-step flow.
 *
 * <p>Base path: {@code /api/v1/candidates/onboarding}
 *
 * <p>All endpoints require a CANDIDATE role and a valid JWT.
 * Each step endpoint saves data, advances the onboarding step, and returns progress.
 */
@RestController
@RequestMapping("/api/v1/candidates/onboarding")
@RequiredArgsConstructor
@Tag(name = "Candidate Onboarding", description = "Multi-step candidate onboarding flow")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('CANDIDATE')")
public class CandidateOnboardingController {

    private final CandidateOnboardingService onboardingService;

    // ── GET: Progress ─────────────────────────────────────────────────────────

    @GetMapping("/progress")
    @Operation(
            summary = "Get onboarding progress",
            description = "Returns the current onboarding step and completion score."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.OnboardingProgress>> getProgress(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Onboarding progress retrieved.",
                onboardingService.getOnboardingProgress(principal.getUserId())));
    }

    // ── POST: Step 1 — Personal Info ──────────────────────────────────────────

    @PostMapping("/step/personal-info")
    @Operation(
            summary = "Step 1: Submit personal information",
            description = "Saves basic personal info and advances to skills selection step."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.OnboardingProgress>> submitPersonalInfo(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody OnboardingRequest.PersonalInfo request) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Personal information saved. Proceed to skills selection.",
                onboardingService.submitPersonalInfo(principal.getUserId(), request)));
    }

    // ── POST: Step 2 — Skills Selection ──────────────────────────────────────

    @PostMapping("/step/skills")
    @Operation(
            summary = "Step 2: Submit skills selection",
            description = "Replaces candidate skills and advances to profile details step."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.OnboardingProgress>> submitSkills(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody OnboardingRequest.SkillsSelection request) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Skills saved. Proceed to profile details.",
                onboardingService.submitSkillsSelection(principal.getUserId(), request)));
    }

    // ── POST: Step 3 — Profile Details ────────────────────────────────────────

    @PostMapping("/step/profile-details")
    @Operation(
            summary = "Step 3: Submit profile details",
            description = "Saves professional details and advances to identity verification step."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.OnboardingProgress>> submitProfileDetails(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody OnboardingRequest.ProfileDetails request) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Profile details saved. Proceed to identity verification.",
                onboardingService.submitProfileDetails(principal.getUserId(), request)));
    }

    // ── POST: Step 4 — Identity Verification (acknowledge) ────────────────────

    @PostMapping("/step/verification/acknowledge")
    @Operation(
            summary = "Step 4: Acknowledge verification step",
            description = "Advances past the verification step. "
                    + "Actual document upload is via /api/v1/candidates/verification endpoints."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.OnboardingProgress>> acknowledgeVerification(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Verification step acknowledged. Proceed to portfolio links.",
                onboardingService.acknowledgeVerificationStep(principal.getUserId())));
    }

    // ── POST: Step 5 — Portfolio Links ────────────────────────────────────────

    @PostMapping("/step/portfolio")
    @Operation(
            summary = "Step 5: Submit portfolio links",
            description = "Saves project and portfolio links and advances to visibility settings."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.OnboardingProgress>> submitPortfolio(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody OnboardingRequest.PortfolioLinks request) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Portfolio links saved. Proceed to visibility settings.",
                onboardingService.submitPortfolioLinks(principal.getUserId(), request)));
    }

    // ── POST: Step 6 — Visibility Settings ───────────────────────────────────

    @PostMapping("/step/visibility")
    @Operation(
            summary = "Step 6: Submit visibility settings (completes onboarding)",
            description = "Saves discovery settings and marks onboarding as complete."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.OnboardingProgress>> submitVisibility(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody OnboardingRequest.VisibilitySettings request) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Onboarding complete! Your profile is now live.",
                onboardingService.submitVisibilitySettings(principal.getUserId(), request)));
    }
}
