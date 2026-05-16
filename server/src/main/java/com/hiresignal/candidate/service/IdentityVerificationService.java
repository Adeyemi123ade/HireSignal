package com.hiresignal.candidate.service;

import com.hiresignal.auth.domain.User;
import com.hiresignal.auth.repository.UserRepository;
import com.hiresignal.candidate.domain.*;
import com.hiresignal.candidate.dto.CandidateResponse;
import com.hiresignal.candidate.dto.VerificationRequest;
import com.hiresignal.candidate.mapper.CandidateMapper;
import com.hiresignal.candidate.repository.*;
import com.hiresignal.common.exception.HireSignalException;
import com.hiresignal.infrastructure.cloudinary.CloudinaryService;
import com.hiresignal.infrastructure.cloudinary.CloudinaryUploadResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

/**
 * Manages the complete identity verification lifecycle for candidates.
 *
 * <p>Flow:
 * <ol>
 *   <li>Candidate initiates with {@link #initiateVerification}</li>
 *   <li>Candidate uploads front ID via {@link #uploadIdDocument}</li>
 *   <li>Candidate uploads selfie via {@link #uploadSelfie}</li>
 *   <li>Candidate submits for review via {@link #submitForReview}</li>
 *   <li>Admin approves or rejects via {@link #reviewVerification}</li>
 *   <li>On approval, candidate profile is marked verified and badge awarded</li>
 * </ol>
 *
 * <p>Expired verifications are detected by a nightly scheduled job.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IdentityVerificationService {

    private static final int MAX_ATTEMPTS = 3;

    private final IdentityVerificationRepository verificationRepository;
    private final CandidateProfileRepository     profileRepository;
    private final VerificationBadgeRepository    badgeRepository;
    private final UserRepository                 userRepository;
    private final CloudinaryService              cloudinaryService;
    private final CandidateOnboardingService     onboardingService;

    // ── Initiation ────────────────────────────────────────────────────────────

    /**
     * Initiates a new identity verification request for the authenticated candidate.
     * At most one active (non-rejected) verification may exist at a time.
     */
    @Transactional
    public CandidateResponse.VerificationStatusResponse initiateVerification(
            UUID userId, VerificationRequest.SubmitVerification req) {

        CandidateProfile profile = onboardingService.getProfileByUserId(userId);

        if (verificationRepository.hasPendingVerification(profile.getId())) {
            throw new HireSignalException(HttpStatus.CONFLICT, "VERIFICATION_ALREADY_PENDING",
                    "A verification is already pending or in review. "
                            + "Wait for the result before resubmitting.");
        }

        // Count total attempts to enforce max-attempts policy
        long pastAttempts = verificationRepository
                .findByCandidateIdOrderByCreatedAtDesc(profile.getId()).size();
        if (pastAttempts >= MAX_ATTEMPTS) {
            throw new HireSignalException(HttpStatus.TOO_MANY_REQUESTS, "MAX_VERIFICATION_ATTEMPTS",
                    "Maximum verification attempts (%d) reached. Contact support.".formatted(MAX_ATTEMPTS));
        }

        IdentityVerification verification = IdentityVerification.builder()
                .candidateProfile(profile)
                .govIdType(req.getGovIdType())
                .govIdNumber(req.getGovIdNumber()) // Encryption handled in production by @Encrypted interceptor
                .govIdCountry(req.getGovIdCountry())
                .govIdExpiryDate(parseDate(req.getGovIdExpiryDate()))
                .status(VerificationStatus.PENDING)
                .build();

        IdentityVerification saved = verificationRepository.save(verification);
        log.info("Identity verification initiated — candidateId={} verificationId={}",
                profile.getId(), saved.getId());

        return CandidateMapper.toVerificationStatus(saved);
    }

    // ── Document Upload ───────────────────────────────────────────────────────

    /**
     * Uploads the front side of the government ID document.
     */
    @Transactional
    public CandidateResponse.VerificationStatusResponse uploadIdDocument(
            UUID userId, UUID verificationId, MultipartFile frontImage, MultipartFile backImage) {

        CandidateProfile profile = onboardingService.getProfileByUserId(userId);
        IdentityVerification verification = getOwnedVerification(verificationId, profile.getId());
        assertResubmittable(verification);

        CloudinaryUploadResult frontResult = cloudinaryService.uploadIdentityDocument(
                frontImage, profile.getId(), "gov_id_front");
        verification.setGovIdFrontUrl(frontResult.getSecureUrl());
        verification.setGovIdFrontPublicId(frontResult.getPublicId());

        if (backImage != null && !backImage.isEmpty()) {
            CloudinaryUploadResult backResult = cloudinaryService.uploadIdentityDocument(
                    backImage, profile.getId(), "gov_id_back");
            verification.setGovIdBackUrl(backResult.getSecureUrl());
            verification.setGovIdBackPublicId(backResult.getPublicId());
        }

        verificationRepository.save(verification);
        log.info("ID document uploaded — verificationId={}", verificationId);
        return CandidateMapper.toVerificationStatus(verification);
    }

    /**
     * Uploads a selfie for face verification against the government ID.
     */
    @Transactional
    public CandidateResponse.VerificationStatusResponse uploadSelfie(
            UUID userId, UUID verificationId, MultipartFile selfie) {

        CandidateProfile profile = onboardingService.getProfileByUserId(userId);
        IdentityVerification verification = getOwnedVerification(verificationId, profile.getId());
        assertResubmittable(verification);

        if (!verification.hasDocumentsUploaded()) {
            throw new HireSignalException(HttpStatus.BAD_REQUEST, "ID_DOCUMENT_REQUIRED",
                    "Please upload your ID document before submitting a selfie.");
        }

        CloudinaryUploadResult selfieResult = cloudinaryService.uploadIdentityDocument(
                selfie, profile.getId(), "selfie");
        verification.setSelfieUrl(selfieResult.getSecureUrl());
        verification.setSelfiePublicId(selfieResult.getPublicId());

        verificationRepository.save(verification);
        log.info("Selfie uploaded — verificationId={}", verificationId);
        return CandidateMapper.toVerificationStatus(verification);
    }

    /**
     * Submits the verification for admin/automated review.
     * Requires both ID document and selfie to be uploaded.
     */
    @Transactional
    public CandidateResponse.VerificationStatusResponse submitForReview(
            UUID userId, UUID verificationId) {

        CandidateProfile profile = onboardingService.getProfileByUserId(userId);
        IdentityVerification verification = getOwnedVerification(verificationId, profile.getId());
        assertResubmittable(verification);

        if (!verification.hasDocumentsUploaded()) {
            throw new HireSignalException(HttpStatus.BAD_REQUEST, "DOCUMENTS_REQUIRED",
                    "Upload your government ID before submitting.");
        }
        if (!verification.hasSelfieUploaded()) {
            throw new HireSignalException(HttpStatus.BAD_REQUEST, "SELFIE_REQUIRED",
                    "Upload a selfie before submitting.");
        }

        verification.submit();
        verificationRepository.save(verification);

        log.info("Verification submitted for review — verificationId={} candidateId={}",
                verificationId, profile.getId());
        return CandidateMapper.toVerificationStatus(verification);
    }

    // ── Status Retrieval ──────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public CandidateResponse.VerificationStatusResponse getVerificationStatus(UUID userId) {
        CandidateProfile profile = onboardingService.getProfileByUserId(userId);
        IdentityVerification verification = verificationRepository
                .findLatestActiveForCandidate(profile.getId())
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND,
                        "VERIFICATION_NOT_FOUND",
                        "No active verification found. Start by initiating one."));
        return CandidateMapper.toVerificationStatus(verification);
    }

    // ── Admin Review ──────────────────────────────────────────────────────────

    /**
     * Admin endpoint: approves or rejects a verification.
     */
    @Transactional
    public CandidateResponse.VerificationStatusResponse reviewVerification(
            UUID adminUserId, UUID verificationId, VerificationRequest.ReviewDecision decision) {

        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND,
                        "USER_NOT_FOUND", "Admin user not found."));

        IdentityVerification verification = verificationRepository.findById(verificationId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND,
                        "VERIFICATION_NOT_FOUND", "Verification not found: " + verificationId));

        if (!verification.getStatus().isUnderReview()) {
            throw new HireSignalException(HttpStatus.CONFLICT, "VERIFICATION_NOT_REVIEWABLE",
                    "This verification is not currently under review (status: " + verification.getStatus() + ").");
        }

        if ("APPROVE".equalsIgnoreCase(decision.getDecision())) {
            verification.approve(admin);
            onApproved(verification);
        } else {
            if (decision.getRejectionReason() == null || decision.getRejectionReason().isBlank()) {
                throw new HireSignalException(HttpStatus.BAD_REQUEST, "REJECTION_REASON_REQUIRED",
                        "A rejection reason must be provided.");
            }
            verification.reject(admin, decision.getRejectionReason());
            log.info("Verification REJECTED — verificationId={} reason={}", verificationId, decision.getRejectionReason());
        }

        verificationRepository.save(verification);
        return CandidateMapper.toVerificationStatus(verification);
    }

    // ── Scheduled Expiry Job ──────────────────────────────────────────────────

    /**
     * Runs nightly to expire verifications that have passed their TTL.
     */
    @Scheduled(cron = "0 0 2 * * *") // 02:00 UTC every day
    @Transactional
    public void expireVerifications() {
        List<IdentityVerification> expired =
                verificationRepository.findExpiredVerifications(Instant.now());

        for (IdentityVerification iv : expired) {
            iv.expire();
            iv.getCandidateProfile().revokeIdentityVerification();
            onboardingService.recomputeCompletionScore(iv.getCandidateProfile());

            badgeRepository.findByCandidateProfileIdAndBadgeType(
                    iv.getCandidateProfile().getId(), VerificationBadge.TYPE_IDENTITY_VERIFIED)
                    .ifPresent(b -> {
                        b.revoke();
                        badgeRepository.save(b);
                    });
        }

        if (!expired.isEmpty()) {
            verificationRepository.saveAll(expired);
            log.info("Expired {} identity verifications", expired.size());
        }
    }

    // ── Internal Helpers ──────────────────────────────────────────────────────

    private void onApproved(IdentityVerification verification) {
        CandidateProfile profile = verification.getCandidateProfile();
        profile.markIdentityVerified();
        onboardingService.recomputeCompletionScore(profile);
        profileRepository.save(profile);

        // Revoke old badge if any, then re-award fresh one
        badgeRepository.findByCandidateProfileIdAndBadgeType(
                profile.getId(), VerificationBadge.TYPE_IDENTITY_VERIFIED)
                .ifPresent(b -> {
                    b.revoke();
                    badgeRepository.save(b);
                });

        badgeRepository.save(VerificationBadge.identityVerified(profile, verification.getExpiresAt()));
        log.info("Verification APPROVED — candidateId={} expiresAt={}", profile.getId(), verification.getExpiresAt());
    }

    private IdentityVerification getOwnedVerification(UUID verificationId, UUID candidateId) {
        return verificationRepository.findById(verificationId)
                .filter(v -> v.getCandidateProfile().getId().equals(candidateId))
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND,
                        "VERIFICATION_NOT_FOUND", "Verification not found or access denied."));
    }

    private void assertResubmittable(IdentityVerification verification) {
        if (verification.getStatus() == VerificationStatus.IN_PROGRESS
                || verification.getStatus() == VerificationStatus.VERIFIED) {
            throw new HireSignalException(HttpStatus.CONFLICT, "VERIFICATION_NOT_EDITABLE",
                    "This verification is currently under review or already verified.");
        }
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;
        try {
            return LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            throw new HireSignalException(HttpStatus.BAD_REQUEST, "INVALID_DATE_FORMAT",
                    "Invalid expiry date format. Use ISO-8601 (YYYY-MM-DD).");
        }
    }
}
