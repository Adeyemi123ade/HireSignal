package com.hiresignal.candidate.dto;

import com.hiresignal.candidate.domain.OnboardingStep;
import com.hiresignal.candidate.domain.CandidateVisibility;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

/**
 * Request DTOs for the candidate onboarding flow.
 *
 * <p>Each inner class maps to a specific onboarding step, validated independently.
 */
public final class OnboardingRequest {

    private OnboardingRequest() {}

    // ── Step 1: Personal Information ──────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "Step 1 — Personal information for onboarding")
    public static class PersonalInfo {

        @NotBlank(message = "Headline is required")
        @Size(max = 200, message = "Headline must be 200 characters or less")
        @Schema(description = "Professional headline", example = "Senior Full-Stack Developer")
        String headline;

        @Size(max = 2000, message = "Bio must be 2000 characters or less")
        @Schema(description = "Short professional bio")
        String bio;

        @Min(value = 0, message = "Years of experience must be non-negative")
        @Max(value = 60, message = "Years of experience seems invalid")
        @Schema(description = "Total years of professional experience", example = "5")
        Integer yearsOfExperience;

        @Size(max = 150, message = "Job title must be 150 characters or less")
        @Schema(description = "Current or most recent job title", example = "Software Engineer")
        String currentJobTitle;

        @Size(max = 150, message = "Company name must be 150 characters or less")
        @Schema(description = "Current or most recent company")
        String currentCompany;

        @Size(max = 150, message = "Desired job title must be 150 characters or less")
        @Schema(description = "Target job title", example = "Lead Backend Engineer")
        String desiredJobTitle;

        @Size(max = 100)
        @Schema(description = "Country of residence", example = "United Arab Emirates")
        String country;

        @Size(max = 100)
        @Schema(description = "City of residence", example = "Dubai")
        String city;

        @Size(max = 60)
        @Schema(description = "IANA timezone", example = "Asia/Dubai")
        String timezone;

        @Schema(description = "Whether the candidate is open to relocation")
        Boolean willingToRelocate;

        @Pattern(
                regexp = "^(ON_SITE|HYBRID|REMOTE|ANY)$",
                message = "remotePreference must be one of: ON_SITE, HYBRID, REMOTE, ANY"
        )
        @Schema(description = "Remote work preference", example = "HYBRID")
        String remotePreference;
    }

    // ── Step 2: Skills Selection ───────────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "Step 2 — Skill selection payload")
    public static class SkillsSelection {

        @NotNull(message = "Skills list is required")
        @Size(min = 1, max = 30, message = "Select between 1 and 30 skills")
        @Schema(description = "List of skills to add")
        List<SkillEntry> skills;

        @Value
        @Builder
        @Schema(description = "An individual skill entry in the selection")
        public static class SkillEntry {

            @NotNull(message = "Skill ID is required")
            @Schema(description = "UUID of the skill to select")
            UUID skillId;

            @NotNull(message = "Skill level is required")
            @Pattern(
                    regexp = "^(BEGINNER|INTERMEDIATE|ADVANCED|EXPERT)$",
                    message = "level must be one of: BEGINNER, INTERMEDIATE, ADVANCED, EXPERT"
            )
            @Schema(description = "Proficiency level", example = "ADVANCED")
            String level;

            @Min(0) @Max(60)
            @Schema(description = "Years of experience with this skill")
            Integer yearsUsed;

            @Schema(description = "Mark as a primary/featured skill")
            Boolean primary;
        }
    }

    // ── Step 3: Profile Details ────────────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "Step 3 — Extended professional profile details")
    public static class ProfileDetails {

        @Min(0) @Max(1_000_000)
        @Schema(description = "Minimum expected annual salary (in salary_currency)", example = "80000")
        Integer salaryMin;

        @Min(0) @Max(10_000_000)
        @Schema(description = "Maximum expected annual salary", example = "120000")
        Integer salaryMax;

        @Size(min = 3, max = 10)
        @Schema(description = "ISO 4217 currency code", example = "USD")
        String salaryCurrency;

        @Schema(description = "Open to contract/freelance work")
        Boolean openToContract;

        @Schema(description = "Open to full-time employment")
        Boolean openToFullTime;

        @Pattern(
                regexp = "^$|^https?://(www\\.)?linkedin\\.com/.*$",
                message = "Must be a valid LinkedIn URL"
        )
        @Schema(description = "LinkedIn profile URL")
        String linkedinUrl;

        @Pattern(
                regexp = "^$|^https?://(www\\.)?github\\.com/.*$",
                message = "Must be a valid GitHub URL"
        )
        @Schema(description = "GitHub profile URL")
        String githubUrl;

        @Size(max = 2048)
        @Schema(description = "Personal portfolio/website URL")
        String portfolioUrl;
    }

    // ── Step 5: Portfolio Links ────────────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "Step 5 — Portfolio project links")
    public static class PortfolioLinks {

        @NotNull
        @Size(max = 20, message = "Maximum 20 portfolio links allowed")
        @Schema(description = "List of portfolio links to add/replace")
        List<PortfolioLinkEntry> links;

        @Value
        @Builder
        public static class PortfolioLinkEntry {

            @NotBlank @Size(max = 200)
            @Schema(description = "Title of the project or link", example = "E-Commerce Platform")
            String title;

            @NotBlank
            @Pattern(regexp = "^https?://.*", message = "URL must start with http:// or https://")
            @Schema(description = "Link URL")
            String url;

            @Size(max = 500)
            @Schema(description = "Short description")
            String description;

            @Pattern(
                    regexp = "^(PROJECT|PUBLICATION|AWARD|OPEN_SOURCE|OTHER)$",
                    message = "linkType must be one of: PROJECT, PUBLICATION, AWARD, OPEN_SOURCE, OTHER"
            )
            @Schema(description = "Type of portfolio item", example = "PROJECT")
            String linkType;

            @Min(0)
            @Schema(description = "Display order position")
            Integer displayOrder;
        }
    }

    // ── Step 6: Visibility Settings ────────────────────────────────────────────

    @Value
    @Builder
    @Schema(description = "Step 6 — Profile visibility and discovery settings")
    public static class VisibilitySettings {

        @Schema(description = "Profile visibility level")
        CandidateVisibility visibility;

        @Schema(description = "Whether the profile appears in recruiter search results")
        Boolean searchable;

        @Schema(description = "Show expected salary to recruiters")
        Boolean showSalary;

        @Schema(description = "Show email address to recruiters")
        Boolean showEmail;

        @Schema(description = "Show phone number to recruiters")
        Boolean showPhone;
    }
}
