package com.hiresignal.candidate.dto;

import com.hiresignal.candidate.domain.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTOs for the candidate module.
 *
 * <p>All are immutable value objects using Lombok {@code @Value} + {@code @Builder}.
 */
public final class CandidateResponse {

    private CandidateResponse() {}

    // ── Profile Response ───────────────────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "Full candidate profile response")
    public static class Profile {

        @Schema(description = "Candidate profile UUID")
        UUID id;

        @Schema(description = "Owning user UUID")
        UUID userId;

        @Schema(description = "Display name (first + last)")
        String fullName;

        @Schema(description = "Email address (only if showEmail or self-view)")
        String email;

        @Schema(description = "Profile avatar URL")
        String avatarUrl;

        @Schema(description = "Professional headline")
        String headline;

        @Schema(description = "Professional bio")
        String bio;

        @Schema(description = "Total years of experience")
        Integer yearsOfExperience;

        @Schema(description = "Current job title")
        String currentJobTitle;

        @Schema(description = "Desired job title")
        String desiredJobTitle;

        @Schema(description = "Country of residence")
        String country;

        @Schema(description = "City of residence")
        String city;

        @Schema(description = "Remote work preference")
        String remotePreference;

        @Schema(description = "Open to relocation")
        boolean willingToRelocate;

        @Schema(description = "LinkedIn profile URL")
        String linkedinUrl;

        @Schema(description = "GitHub profile URL")
        String githubUrl;

        @Schema(description = "Portfolio website URL")
        String portfolioUrl;

        @Schema(description = "Profile completion score (0–100)")
        int completionScore;

        @Schema(description = "Whether identity has been verified")
        boolean identityVerified;

        @Schema(description = "Current onboarding step")
        OnboardingStep onboardingStep;

        @Schema(description = "Whether onboarding is complete")
        boolean onboardingComplete;

        @Schema(description = "Candidate skills")
        List<SkillEntry> skills;

        @Schema(description = "Portfolio links")
        List<PortfolioLinkEntry> portfolioLinks;

        @Schema(description = "Awarded verification badges")
        List<BadgeEntry> badges;

        @Schema(description = "Profile visibility setting")
        CandidateVisibility visibility;

        @Schema(description = "Profile creation timestamp")
        Instant createdAt;
    }

    // ── Onboarding Progress Response ───────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "Onboarding step progress response")
    public static class OnboardingProgress {

        @Schema(description = "Candidate profile UUID")
        UUID candidateId;

        @Schema(description = "Current onboarding step")
        OnboardingStep currentStep;

        @Schema(description = "Whether onboarding is complete")
        boolean completed;

        @Schema(description = "Completion timestamp (null if not complete)")
        Instant completedAt;

        @Schema(description = "Profile completion score (0–100)")
        int completionScore;

        @Schema(description = "Message about the next action to take")
        String nextActionMessage;
    }

    // ── Skill Entry (nested in profile) ───────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "A candidate skill entry")
    public static class SkillEntry {

        UUID id;
        UUID skillId;
        String skillName;
        String skillSlug;
        String categoryName;
        SkillLevel level;
        Integer yearsUsed;
        boolean primary;
    }

    // ── Portfolio Link Entry ───────────────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "A portfolio link entry")
    public static class PortfolioLinkEntry {

        UUID id;
        String title;
        String url;
        String description;
        PortfolioLinkType linkType;
        int displayOrder;
        Instant createdAt;
    }

    // ── Badge Entry ────────────────────────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "A verification badge entry")
    public static class BadgeEntry {

        UUID id;
        String badgeType;
        String badgeLabel;
        Instant awardedAt;
        Instant expiresAt;
        boolean valid;
    }

    // ── Dashboard Response ─────────────────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "Candidate dashboard summary")
    public static class Dashboard {

        @Schema(description = "Candidate profile UUID")
        UUID candidateId;

        @Schema(description = "Display name")
        String fullName;

        @Schema(description = "Profile avatar URL")
        String avatarUrl;

        @Schema(description = "Professional headline")
        String headline;

        @Schema(description = "Profile completion score (0–100)")
        int completionScore;

        @Schema(description = "Whether onboarding is complete")
        boolean onboardingComplete;

        @Schema(description = "Current onboarding step (null if complete)")
        OnboardingStep pendingStep;

        @Schema(description = "Whether identity has been verified")
        boolean identityVerified;

        @Schema(description = "Active verification badges")
        List<BadgeEntry> badges;

        @Schema(description = "Primary (featured) skills")
        List<SkillEntry> primarySkills;

        @Schema(description = "Profile visibility setting")
        CandidateVisibility visibility;

        @Schema(description = "Resume download URL (null if not uploaded)")
        String resumeUrl;
    }

    // ── Skill Category Response ────────────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "A skill category with its skills")
    public static class SkillCategoryResponse {

        UUID id;
        String name;
        String slug;
        String description;
        String iconUrl;
        int sortOrder;
        List<SkillSummary> skills;
        List<SkillCategoryResponse> children;
    }

    @Value
    @Builder
    @Schema(description = "Condensed skill summary for listing")
    public static class SkillSummary {

        UUID id;
        String name;
        String slug;
        boolean verified;
        long usageCount;
    }

    // ── Verification Status Response ───────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "Identity verification status for the candidate")
    public static class VerificationStatusResponse {

        UUID verificationId;
        VerificationStatus status;
        boolean documentsUploaded;
        boolean selfieUploaded;
        boolean faceVerified;
        String rejectionReason;
        Instant submittedAt;
        Instant verifiedAt;
        Instant expiresAt;
        int attemptCount;
        String nextAction;
    }
}
