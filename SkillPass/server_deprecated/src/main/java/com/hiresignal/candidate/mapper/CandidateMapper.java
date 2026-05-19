package com.hiresignal.candidate.mapper;

import com.hiresignal.candidate.domain.*;
import com.hiresignal.candidate.dto.CandidateResponse;
import lombok.experimental.UtilityClass;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

/**
 * Stateless mapper for converting candidate domain entities to response DTOs.
 *
 * <p>Keeps mapping logic centralized and tested separately from business logic.
 * Visibility rules (e.g., hiding email for non-owners) must be applied by
 * the service layer before calling these mappers.
 */
@UtilityClass
public class CandidateMapper {

    // ── Profile ───────────────────────────────────────────────────────────────

    /**
     * Maps a {@link CandidateProfile} to a full profile response.
     *
     * @param profile    the candidate profile
     * @param showEmail  whether to include the email (true for self-view / admin)
     */
    public static CandidateResponse.Profile toProfileResponse(CandidateProfile profile, boolean showEmail) {
        return CandidateResponse.Profile.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .fullName(profile.getUser().getFullName())
                .email(showEmail ? profile.getUser().getEmail() : null)
                .avatarUrl(profile.getUser().getAvatarUrl())
                .headline(profile.getHeadline())
                .bio(profile.getBio())
                .yearsOfExperience(profile.getYearsOfExperience())
                .currentJobTitle(profile.getCurrentJobTitle())
                .desiredJobTitle(profile.getDesiredJobTitle())
                .country(profile.getCountry())
                .city(profile.getCity())
                .remotePreference(profile.getRemotePreference())
                .willingToRelocate(profile.isWillingToRelocate())
                .linkedinUrl(profile.getLinkedinUrl())
                .githubUrl(profile.getGithubUrl())
                .portfolioUrl(profile.getPortfolioUrl())
                .completionScore(profile.getCompletionScore())
                .identityVerified(profile.isIdentityVerified())
                .onboardingStep(profile.getOnboardingStep())
                .onboardingComplete(profile.isOnboardingComplete())
                .skills(toSkillEntries(profile.getSkills()))
                .portfolioLinks(toPortfolioLinkEntries(profile.getPortfolioLinks()))
                .badges(toBadgeEntries(profile.getBadges()))
                .visibility(profile.getVisibility())
                .createdAt(profile.getCreatedAt())
                .build();
    }

    // ── Dashboard ─────────────────────────────────────────────────────────────

    public static CandidateResponse.Dashboard toDashboard(CandidateProfile profile) {
        List<CandidateResponse.SkillEntry> primarySkills = profile.getSkills() == null
                ? Collections.emptyList()
                : profile.getSkills().stream()
                        .filter(CandidateSkill::isPrimary)
                        .map(CandidateMapper::toSkillEntry)
                        .toList();

        return CandidateResponse.Dashboard.builder()
                .candidateId(profile.getId())
                .fullName(profile.getUser().getFullName())
                .avatarUrl(profile.getUser().getAvatarUrl())
                .headline(profile.getHeadline())
                .completionScore(profile.getCompletionScore())
                .onboardingComplete(profile.isOnboardingComplete())
                .pendingStep(profile.isOnboardingComplete() ? null : profile.getOnboardingStep())
                .identityVerified(profile.isIdentityVerified())
                .badges(toBadgeEntries(profile.getBadges()))
                .primarySkills(primarySkills)
                .visibility(profile.getVisibility())
                .resumeUrl(profile.getResumeUrl())
                .build();
    }

    // ── Onboarding Progress ───────────────────────────────────────────────────

    public static CandidateResponse.OnboardingProgress toOnboardingProgress(CandidateProfile profile) {
        String nextAction = profile.isOnboardingComplete()
                ? "Your profile is complete. Start exploring jobs!"
                : nextActionMessage(profile.getOnboardingStep());

        return CandidateResponse.OnboardingProgress.builder()
                .candidateId(profile.getId())
                .currentStep(profile.getOnboardingStep())
                .completed(profile.isOnboardingComplete())
                .completedAt(profile.getOnboardingCompletedAt())
                .completionScore(profile.getCompletionScore())
                .nextActionMessage(nextAction)
                .build();
    }

    // ── Skills ────────────────────────────────────────────────────────────────

    public static List<CandidateResponse.SkillEntry> toSkillEntries(List<CandidateSkill> skills) {
        if (skills == null) return Collections.emptyList();
        return skills.stream().map(CandidateMapper::toSkillEntry).toList();
    }

    public static CandidateResponse.SkillEntry toSkillEntry(CandidateSkill cs) {
        return CandidateResponse.SkillEntry.builder()
                .id(cs.getId())
                .skillId(cs.getSkill().getId())
                .skillName(cs.getSkill().getName())
                .skillSlug(cs.getSkill().getSlug())
                .categoryName(cs.getSkill().getCategory().getName())
                .level(cs.getLevel())
                .yearsUsed(cs.getYearsUsed())
                .primary(cs.isPrimary())
                .build();
    }

    // ── Portfolio Links ────────────────────────────────────────────────────────

    public static List<CandidateResponse.PortfolioLinkEntry> toPortfolioLinkEntries(List<PortfolioLink> links) {
        if (links == null) return Collections.emptyList();
        return links.stream().map(CandidateMapper::toPortfolioLinkEntry).toList();
    }

    public static CandidateResponse.PortfolioLinkEntry toPortfolioLinkEntry(PortfolioLink link) {
        return CandidateResponse.PortfolioLinkEntry.builder()
                .id(link.getId())
                .title(link.getTitle())
                .url(link.getUrl())
                .description(link.getDescription())
                .linkType(link.getLinkType())
                .displayOrder(link.getDisplayOrder())
                .createdAt(link.getCreatedAt())
                .build();
    }

    // ── Badges ────────────────────────────────────────────────────────────────

    public static List<CandidateResponse.BadgeEntry> toBadgeEntries(List<VerificationBadge> badges) {
        if (badges == null) return Collections.emptyList();
        return badges.stream()
                .filter(VerificationBadge::isActive)
                .map(CandidateMapper::toBadgeEntry)
                .toList();
    }

    public static CandidateResponse.BadgeEntry toBadgeEntry(VerificationBadge badge) {
        return CandidateResponse.BadgeEntry.builder()
                .id(badge.getId())
                .badgeType(badge.getBadgeType())
                .badgeLabel(badge.getBadgeLabel())
                .awardedAt(badge.getAwardedAt())
                .expiresAt(badge.getExpiresAt())
                .valid(badge.isValid())
                .build();
    }

    // ── Skill Categories ───────────────────────────────────────────────────────

    public static CandidateResponse.SkillCategoryResponse toCategoryResponse(SkillCategory category) {
        return CandidateResponse.SkillCategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .iconUrl(category.getIconUrl())
                .sortOrder(category.getSortOrder())
                .skills(category.getSkills() == null
                        ? Collections.emptyList()
                        : category.getSkills().stream()
                                .filter(Skill::isActive)
                                .map(CandidateMapper::toSkillSummary)
                                .toList())
                .children(category.getChildren() == null
                        ? Collections.emptyList()
                        : category.getChildren().stream()
                                .filter(SkillCategory::isActive)
                                .map(CandidateMapper::toCategoryResponse)
                                .toList())
                .build();
    }

    public static CandidateResponse.SkillSummary toSkillSummary(Skill skill) {
        return CandidateResponse.SkillSummary.builder()
                .id(skill.getId())
                .name(skill.getName())
                .slug(skill.getSlug())
                .verified(skill.isVerified())
                .usageCount(skill.getUsageCount())
                .build();
    }

    // ── Verification Status ────────────────────────────────────────────────────

    public static CandidateResponse.VerificationStatusResponse toVerificationStatus(
            IdentityVerification iv) {
        String nextAction = buildVerificationNextAction(iv);
        return CandidateResponse.VerificationStatusResponse.builder()
                .verificationId(iv.getId())
                .status(iv.getStatus())
                .documentsUploaded(iv.hasDocumentsUploaded())
                .selfieUploaded(iv.hasSelfieUploaded())
                .faceVerified(iv.isFaceVerified())
                .rejectionReason(iv.getRejectionReason())
                .submittedAt(iv.getSubmittedAt())
                .verifiedAt(iv.getVerifiedAt())
                .expiresAt(iv.getExpiresAt())
                .attemptCount(iv.getAttemptCount())
                .nextAction(nextAction)
                .build();
    }

    // ── Internal Helpers ──────────────────────────────────────────────────────

    private static String nextActionMessage(OnboardingStep step) {
        return switch (step) {
            case PERSONAL_INFO          -> "Add your basic personal information to get started.";
            case SKILLS_SELECTION       -> "Select the skills that best represent your expertise.";
            case PROFILE_DETAILS        -> "Complete your professional profile and salary preferences.";
            case IDENTITY_VERIFICATION  -> "Verify your identity to unlock the verified badge.";
            case PORTFOLIO_LINKS        -> "Add links to your portfolio, GitHub, and projects.";
            case VISIBILITY_SETTINGS    -> "Configure who can discover your profile.";
            case COMPLETED              -> "Your profile is complete!";
        };
    }

    private static String buildVerificationNextAction(IdentityVerification iv) {
        return switch (iv.getStatus()) {
            case PENDING     -> "Your verification is queued for review. We'll notify you soon.";
            case IN_PROGRESS -> "Your verification is currently being reviewed.";
            case VERIFIED    -> "Your identity has been verified. ✓";
            case REJECTED    -> "Your verification was rejected. Please re-submit with valid documents.";
            case EXPIRED     -> "Your verification has expired. Please re-submit to renew.";
        };
    }
}
