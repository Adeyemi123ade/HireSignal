package com.hiresignal.candidate.service;

import com.hiresignal.auth.domain.User;
import com.hiresignal.auth.domain.UserRole;
import com.hiresignal.auth.repository.UserRepository;
import com.hiresignal.candidate.domain.*;
import com.hiresignal.candidate.dto.CandidateResponse;
import com.hiresignal.candidate.dto.OnboardingRequest;
import com.hiresignal.candidate.mapper.CandidateMapper;
import com.hiresignal.candidate.repository.*;
import com.hiresignal.common.exception.HireSignalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Orchestrates the candidate onboarding flow (6 sequential steps).
 *
 * <p>Each step method validates the current step, persists data, advances the step,
 * recomputes the completion score, and returns an {@link CandidateResponse.OnboardingProgress}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CandidateOnboardingService {

    private final CandidateProfileRepository  profileRepository;
    private final SkillRepository             skillRepository;
    private final CandidateSkillRepository    candidateSkillRepository;
    private final PortfolioLinkRepository     portfolioLinkRepository;
    private final VerificationBadgeRepository badgeRepository;
    private final UserRepository              userRepository;

    // ── Profile Initialization ────────────────────────────────────────────────

    /**
     * Creates a new candidate profile on first registration.
     * Idempotent — returns existing profile if already created.
     */
    @Transactional
    public CandidateProfile initializeProfile(UUID userId) {
        if (profileRepository.existsByUserId(userId)) {
            return profileRepository.findByUserId(userId).orElseThrow();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new HireSignalException(
                        HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found: " + userId));

        if (user.getRole() != UserRole.CANDIDATE) {
            throw new HireSignalException(HttpStatus.FORBIDDEN, "NOT_A_CANDIDATE",
                    "Only CANDIDATE users can have a candidate profile.");
        }

        CandidateProfile profile = CandidateProfile.builder()
                .user(user)
                .onboardingStep(OnboardingStep.PERSONAL_INFO)
                .visibility(CandidateVisibility.PUBLIC)
                .build();

        CandidateProfile saved = profileRepository.save(profile);
        log.info("CandidateProfile initialized — userId={} profileId={}", userId, saved.getId());

        if (user.isEmailVerified()) {
            awardEmailVerifiedBadge(saved);
        }

        return saved;
    }

    // ── Onboarding Steps ─────────────────────────────────────────────────────

    /** Step 1: Personal information. */
    @Transactional
    public CandidateResponse.OnboardingProgress submitPersonalInfo(
            UUID userId, OnboardingRequest.PersonalInfo req) {

        CandidateProfile profile = getProfileByUserId(userId);
        assertAtStep(profile, OnboardingStep.PERSONAL_INFO);

        profile.setHeadline(req.getHeadline());
        profile.setBio(req.getBio());
        profile.setYearsOfExperience(req.getYearsOfExperience());
        profile.setCurrentJobTitle(req.getCurrentJobTitle());
        profile.setCurrentCompany(req.getCurrentCompany());
        profile.setDesiredJobTitle(req.getDesiredJobTitle());
        profile.setCountry(req.getCountry());
        profile.setCity(req.getCity());
        profile.setTimezone(req.getTimezone());
        profile.setWillingToRelocate(Boolean.TRUE.equals(req.getWillingToRelocate()));
        profile.setRemotePreference(req.getRemotePreference());

        profile.advanceOnboarding();
        recomputeCompletionScore(profile);
        profileRepository.save(profile);

        log.info("Step 1 complete — candidateId={}", profile.getId());
        return CandidateMapper.toOnboardingProgress(profile);
    }

    /** Step 2: Skills selection. */
    @Transactional
    public CandidateResponse.OnboardingProgress submitSkillsSelection(
            UUID userId, OnboardingRequest.SkillsSelection req) {

        CandidateProfile profile = getProfileByUserId(userId);
        assertAtStep(profile, OnboardingStep.SKILLS_SELECTION);

        // Decrement usage for skills being replaced
        candidateSkillRepository.findByCandidateIdWithSkill(profile.getId())
                .forEach(cs -> skillRepository.decrementUsageCount(cs.getSkill().getId()));
        profile.getSkills().clear();
        profileRepository.saveAndFlush(profile);

        for (OnboardingRequest.SkillsSelection.SkillEntry entry : req.getSkills()) {
            Skill skill = skillRepository.findById(entry.getSkillId())
                    .filter(Skill::isActive)
                    .orElseThrow(() -> new HireSignalException(HttpStatus.BAD_REQUEST,
                            "SKILL_NOT_FOUND", "Skill not found: " + entry.getSkillId()));

            if (candidateSkillRepository.existsByCandidateProfileIdAndSkillId(profile.getId(), skill.getId())) {
                continue;
            }

            CandidateSkill cs = CandidateSkill.builder()
                    .candidateProfile(profile)
                    .skill(skill)
                    .level(SkillLevel.valueOf(entry.getLevel()))
                    .yearsUsed(entry.getYearsUsed())
                    .primary(Boolean.TRUE.equals(entry.getPrimary()))
                    .build();
            profile.getSkills().add(cs);
            skillRepository.incrementUsageCount(skill.getId());
        }

        profile.advanceOnboarding();
        recomputeCompletionScore(profile);
        profileRepository.save(profile);

        log.info("Step 2 complete — candidateId={} skills={}", profile.getId(), req.getSkills().size());
        return CandidateMapper.toOnboardingProgress(profile);
    }

    /** Step 3: Professional profile details. */
    @Transactional
    public CandidateResponse.OnboardingProgress submitProfileDetails(
            UUID userId, OnboardingRequest.ProfileDetails req) {

        CandidateProfile profile = getProfileByUserId(userId);
        assertAtStep(profile, OnboardingStep.PROFILE_DETAILS);

        if (req.getSalaryMin() != null)      profile.setSalaryMin(req.getSalaryMin());
        if (req.getSalaryMax() != null)      profile.setSalaryMax(req.getSalaryMax());
        if (req.getSalaryCurrency() != null) profile.setSalaryCurrency(req.getSalaryCurrency());
        if (req.getOpenToContract() != null) profile.setOpenToContract(req.getOpenToContract());
        if (req.getOpenToFullTime() != null) profile.setOpenToFullTime(req.getOpenToFullTime());
        if (req.getLinkedinUrl() != null)    profile.setLinkedinUrl(req.getLinkedinUrl());
        if (req.getGithubUrl() != null)      profile.setGithubUrl(req.getGithubUrl());
        if (req.getPortfolioUrl() != null)   profile.setPortfolioUrl(req.getPortfolioUrl());

        profile.advanceOnboarding();
        recomputeCompletionScore(profile);
        profileRepository.save(profile);

        log.info("Step 3 complete — candidateId={}", profile.getId());
        return CandidateMapper.toOnboardingProgress(profile);
    }

    /** Step 4: Acknowledge identity verification step (upload handled separately). */
    @Transactional
    public CandidateResponse.OnboardingProgress acknowledgeVerificationStep(UUID userId) {
        CandidateProfile profile = getProfileByUserId(userId);
        assertAtStep(profile, OnboardingStep.IDENTITY_VERIFICATION);
        profile.advanceOnboarding();
        profileRepository.save(profile);
        log.info("Step 4 acknowledged — candidateId={}", profile.getId());
        return CandidateMapper.toOnboardingProgress(profile);
    }

    /** Step 5: Portfolio links. */
    @Transactional
    public CandidateResponse.OnboardingProgress submitPortfolioLinks(
            UUID userId, OnboardingRequest.PortfolioLinks req) {

        CandidateProfile profile = getProfileByUserId(userId);
        assertAtStep(profile, OnboardingStep.PORTFOLIO_LINKS);

        profile.getPortfolioLinks().clear();
        profileRepository.saveAndFlush(profile);

        int order = 0;
        for (OnboardingRequest.PortfolioLinks.PortfolioLinkEntry entry : req.getLinks()) {
            PortfolioLink link = PortfolioLink.builder()
                    .candidateProfile(profile)
                    .title(entry.getTitle())
                    .url(entry.getUrl())
                    .description(entry.getDescription())
                    .linkType(entry.getLinkType() != null
                            ? PortfolioLinkType.valueOf(entry.getLinkType())
                            : PortfolioLinkType.PROJECT)
                    .displayOrder(entry.getDisplayOrder() != null ? entry.getDisplayOrder() : order++)
                    .build();
            profile.getPortfolioLinks().add(link);
        }

        profile.advanceOnboarding();
        recomputeCompletionScore(profile);
        profileRepository.save(profile);

        log.info("Step 5 complete — candidateId={} links={}", profile.getId(), req.getLinks().size());
        return CandidateMapper.toOnboardingProgress(profile);
    }

    /** Step 6: Visibility settings — completes onboarding. */
    @Transactional
    public CandidateResponse.OnboardingProgress submitVisibilitySettings(
            UUID userId, OnboardingRequest.VisibilitySettings req) {

        CandidateProfile profile = getProfileByUserId(userId);
        assertAtStep(profile, OnboardingStep.VISIBILITY_SETTINGS);

        if (req.getVisibility() != null) profile.setVisibility(req.getVisibility());
        if (req.getSearchable() != null) profile.setSearchable(req.getSearchable());
        if (req.getShowSalary() != null) profile.setShowSalary(req.getShowSalary());
        if (req.getShowEmail() != null)  profile.setShowEmail(req.getShowEmail());
        if (req.getShowPhone() != null)  profile.setShowPhone(req.getShowPhone());

        profile.advanceOnboarding();
        recomputeCompletionScore(profile);
        profileRepository.save(profile);

        if (profile.getCompletionScore() >= 80) {
            awardProfileCompleteBadge(profile);
        }

        log.info("Onboarding COMPLETED — candidateId={} score={}", profile.getId(), profile.getCompletionScore());
        return CandidateMapper.toOnboardingProgress(profile);
    }

    // ── Profile Retrieval ────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public CandidateResponse.Profile getSelfProfile(UUID userId) {
        CandidateProfile profile = profileRepository.findDashboardProfile(userId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND,
                        "PROFILE_NOT_FOUND", "Candidate profile not found."));
        return CandidateMapper.toProfileResponse(profile, true);
    }

    @Transactional(readOnly = true)
    public CandidateResponse.Dashboard getDashboard(UUID userId) {
        CandidateProfile profile = profileRepository.findDashboardProfile(userId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND,
                        "PROFILE_NOT_FOUND", "Candidate profile not found."));
        return CandidateMapper.toDashboard(profile);
    }

    @Transactional(readOnly = true)
    public CandidateResponse.OnboardingProgress getOnboardingProgress(UUID userId) {
        return CandidateMapper.toOnboardingProgress(getProfileByUserId(userId));
    }

    @Transactional
    public CandidateResponse.Profile updateProfile(UUID userId, OnboardingRequest.PersonalInfo req) {
        CandidateProfile profile = getProfileByUserId(userId);
        if (req.getHeadline() != null)          profile.setHeadline(req.getHeadline());
        if (req.getBio() != null)               profile.setBio(req.getBio());
        if (req.getYearsOfExperience() != null) profile.setYearsOfExperience(req.getYearsOfExperience());
        if (req.getCurrentJobTitle() != null)   profile.setCurrentJobTitle(req.getCurrentJobTitle());
        if (req.getCurrentCompany() != null)    profile.setCurrentCompany(req.getCurrentCompany());
        if (req.getDesiredJobTitle() != null)   profile.setDesiredJobTitle(req.getDesiredJobTitle());
        if (req.getCountry() != null)           profile.setCountry(req.getCountry());
        if (req.getCity() != null)              profile.setCity(req.getCity());
        if (req.getTimezone() != null)          profile.setTimezone(req.getTimezone());
        if (req.getWillingToRelocate() != null) profile.setWillingToRelocate(req.getWillingToRelocate());
        if (req.getRemotePreference() != null)  profile.setRemotePreference(req.getRemotePreference());
        recomputeCompletionScore(profile);
        profileRepository.save(profile);
        return CandidateMapper.toProfileResponse(profile, true);
    }

    @Transactional
    public CandidateResponse.Profile updateVisibility(UUID userId, OnboardingRequest.VisibilitySettings req) {
        CandidateProfile profile = getProfileByUserId(userId);
        if (req.getVisibility() != null) profile.setVisibility(req.getVisibility());
        if (req.getSearchable() != null) profile.setSearchable(req.getSearchable());
        if (req.getShowSalary() != null) profile.setShowSalary(req.getShowSalary());
        if (req.getShowEmail() != null)  profile.setShowEmail(req.getShowEmail());
        if (req.getShowPhone() != null)  profile.setShowPhone(req.getShowPhone());
        profileRepository.save(profile);
        return CandidateMapper.toProfileResponse(profile, true);
    }

    // ── Completion Score ─────────────────────────────────────────────────────

    /**
     * Computes a 0–100 profile completion score and stores it on the profile.
     *
     * <p>Weights: headline/bio 20pt | location/exp 10pt | skills 20pt |
     * links 10pt | portfolio 10pt | identity verified 20pt | onboarding done 10pt.
     */
    public void recomputeCompletionScore(CandidateProfile profile) {
        int score = 0;
        if (profile.getHeadline() != null && !profile.getHeadline().isBlank()) score += 10;
        if (profile.getBio() != null && !profile.getBio().isBlank())           score += 10;
        if (profile.getCountry() != null)                                       score += 5;
        if (profile.getYearsOfExperience() != null)                             score += 5;

        long skillCount = candidateSkillRepository.countByCandidateProfileIdAndDeletedAtIsNull(profile.getId());
        if (skillCount >= 3)      score += 20;
        else if (skillCount >= 1) score += 10;

        if (profile.getLinkedinUrl() != null) score += 5;
        if (profile.getGithubUrl() != null)   score += 5;

        long portfolioCount = portfolioLinkRepository.countByCandidateProfileIdAndDeletedAtIsNull(profile.getId());
        if (portfolioCount >= 1) score += 10;

        if (profile.isIdentityVerified())    score += 20;
        if (profile.isOnboardingComplete())  score += 10;

        profile.setCompletionScore(Math.min(score, 100));
    }

    // ── Badge Helpers ────────────────────────────────────────────────────────

    void awardEmailVerifiedBadge(CandidateProfile profile) {
        if (!badgeRepository.existsByCandidateProfileIdAndBadgeTypeAndActiveTrue(
                profile.getId(), VerificationBadge.TYPE_EMAIL_VERIFIED)) {
            badgeRepository.save(VerificationBadge.emailVerified(profile));
        }
    }

    private void awardProfileCompleteBadge(CandidateProfile profile) {
        if (!badgeRepository.existsByCandidateProfileIdAndBadgeTypeAndActiveTrue(
                profile.getId(), VerificationBadge.TYPE_PROFILE_COMPLETE)) {
            badgeRepository.save(VerificationBadge.profileComplete(profile));
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    CandidateProfile getProfileByUserId(UUID userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND,
                        "PROFILE_NOT_FOUND", "Candidate profile not found."));
    }

    private void assertAtStep(CandidateProfile profile, OnboardingStep expected) {
        if (profile.getOnboardingStep().isBefore(expected)) {
            throw new HireSignalException(HttpStatus.CONFLICT, "ONBOARDING_STEP_SKIPPED",
                    "Complete step '%s' before '%s'.".formatted(profile.getOnboardingStep(), expected));
        }
    }
}
