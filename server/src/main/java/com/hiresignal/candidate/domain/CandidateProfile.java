package com.hiresignal.candidate.domain;

import com.hiresignal.auth.domain.User;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Extended candidate profile, linked one-to-one with {@link User}.
 *
 * <p>Represents everything beyond core authentication: professional identity,
 * onboarding progress, skills, portfolio, verification status, and discovery
 * visibility settings.
 *
 * <p><b>Design decisions:</b>
 * <ul>
 *   <li>Separate from {@link User} to keep the auth module focused and clean</li>
 *   <li>Onboarding step is tracked on the entity — the service enforces progression</li>
 *   <li>Completion score (0–100) is computed by {@code CandidateProfileService}
 *       and stored denormalized for fast queries</li>
 *   <li>Identity verification badge is derived from the related
 *       {@link IdentityVerification} but cached here to avoid joins</li>
 * </ul>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "candidate_profiles",
        indexes = {
                @Index(name = "idx_candidate_profiles_user",       columnList = "user_id",         unique = true),
                @Index(name = "idx_candidate_profiles_visibility", columnList = "visibility"),
                @Index(name = "idx_candidate_profiles_searchable", columnList = "searchable"),
                @Index(name = "idx_candidate_profiles_verified",   columnList = "identity_verified"),
        }
)
public class CandidateProfile extends BaseEntity {

    // ── Ownership ─────────────────────────────────────────────────────────────

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // ── Onboarding Progress ───────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "onboarding_step", nullable = false, length = 30)
    @Builder.Default
    private OnboardingStep onboardingStep = OnboardingStep.PERSONAL_INFO;

    @Column(name = "onboarding_completed_at")
    private Instant onboardingCompletedAt;

    // ── Professional Details ───────────────────────────────────────────────────

    /** Short professional headline shown on the candidate card (e.g., "Senior React Developer"). */
    @Column(name = "headline", length = 200)
    private String headline;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;

    @Column(name = "current_job_title", length = 150)
    private String currentJobTitle;

    @Column(name = "current_company", length = 150)
    private String currentCompany;

    @Column(name = "desired_job_title", length = 150)
    private String desiredJobTitle;

    // ── Location ──────────────────────────────────────────────────────────────

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "timezone", length = 60)
    private String timezone;

    @Column(name = "willing_to_relocate", nullable = false)
    @Builder.Default
    private boolean willingToRelocate = false;

    /** Candidate's preferred work arrangement: ON_SITE, HYBRID, REMOTE, ANY. */
    @Column(name = "remote_preference", length = 30)
    private String remotePreference;

    // ── Compensation Preferences ───────────────────────────────────────────────

    @Column(name = "salary_min")
    private Integer salaryMin;

    @Column(name = "salary_max")
    private Integer salaryMax;

    @Column(name = "salary_currency", length = 10)
    @Builder.Default
    private String salaryCurrency = "USD";

    @Column(name = "open_to_contract", nullable = false)
    @Builder.Default
    private boolean openToContract = false;

    @Column(name = "open_to_full_time", nullable = false)
    @Builder.Default
    private boolean openToFullTime = true;

    // ── External Profiles ─────────────────────────────────────────────────────

    @Column(name = "linkedin_url")
    private String linkedinUrl;

    @Column(name = "github_url")
    private String githubUrl;

    @Column(name = "portfolio_url")
    private String portfolioUrl;

    @Column(name = "resume_url")
    private String resumeUrl;

    @Column(name = "resume_public_id")
    private String resumePublicId;

    // ── Visibility & Discovery ─────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false, length = 20)
    @Builder.Default
    private CandidateVisibility visibility = CandidateVisibility.PUBLIC;

    @Column(name = "searchable", nullable = false)
    @Builder.Default
    private boolean searchable = true;

    @Column(name = "show_salary", nullable = false)
    @Builder.Default
    private boolean showSalary = false;

    @Column(name = "show_email", nullable = false)
    @Builder.Default
    private boolean showEmail = false;

    @Column(name = "show_phone", nullable = false)
    @Builder.Default
    private boolean showPhone = false;

    // ── Contact ───────────────────────────────────────────────────────────────

    @Column(name = "phone_number", length = 30)
    private String phoneNumber;

    @Column(name = "phone_verified", nullable = false)
    @Builder.Default
    private boolean phoneVerified = false;

    // ── Profile Quality ───────────────────────────────────────────────────────

    /**
     * Profile completion score (0–100).
     * Computed by {@code CandidateProfileService#computeCompletionScore} and
     * stored denormalized for fast sorting in recruiter search.
     */
    @Column(name = "completion_score", nullable = false)
    @Builder.Default
    private int completionScore = 0;

    /**
     * Cached identity verification badge status.
     * Updated by {@code IdentityVerificationService} when a verification reaches {@code VERIFIED}.
     */
    @Column(name = "identity_verified", nullable = false)
    @Builder.Default
    private boolean identityVerified = false;

    // ── Relationships ─────────────────────────────────────────────────────────

    @OneToMany(mappedBy = "candidateProfile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CandidateSkill> skills = new ArrayList<>();

    @OneToMany(mappedBy = "candidateProfile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PortfolioLink> portfolioLinks = new ArrayList<>();

    @OneToMany(mappedBy = "candidateProfile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<IdentityVerification> identityVerifications = new ArrayList<>();

    @OneToMany(mappedBy = "candidateProfile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<VerificationBadge> badges = new ArrayList<>();

    // ── Lifecycle Helpers ─────────────────────────────────────────────────────

    /** Advances the onboarding step to the next one. */
    public void advanceOnboarding() {
        this.onboardingStep = this.onboardingStep.next();
        if (this.onboardingStep.isCompleted()) {
            this.onboardingCompletedAt = Instant.now();
        }
    }

    /** Completes the onboarding flow directly. */
    public void completeOnboarding() {
        this.onboardingStep         = OnboardingStep.COMPLETED;
        this.onboardingCompletedAt  = Instant.now();
    }

    /** @return {@code true} if onboarding has been completed. */
    @Transient
    public boolean isOnboardingComplete() {
        return onboardingStep == OnboardingStep.COMPLETED;
    }

    /** Sets the identity-verified badge and updates visibility rules. */
    public void markIdentityVerified() {
        this.identityVerified = true;
        // If the candidate chose VERIFIED_ONLY, keep it — trust is established
        // If they chose PUBLIC, that remains; PRIVATE also remains
    }

    /** Revokes the identity-verified badge (e.g., expired verification). */
    public void revokeIdentityVerification() {
        this.identityVerified = false;
    }
}
