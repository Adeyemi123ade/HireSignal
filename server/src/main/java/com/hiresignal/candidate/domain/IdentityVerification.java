package com.hiresignal.candidate.domain;

import com.hiresignal.auth.domain.User;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Identity verification record for a candidate.
 *
 * <p>Stores the complete KYC data including government ID document uploads
 * and face verification results. Each candidate may have at most one
 * active (non-rejected, non-expired) verification at a time.
 *
 * <p><b>Security design:</b>
 * <ul>
 *   <li>Government ID number is encrypted by the service before persistence</li>
 *   <li>Document uploads use Cloudinary private delivery — never publicly accessible</li>
 *   <li>Face match score is stored for audit purposes only</li>
 *   <li>{@code providerResult} holds the raw JSON response from the external KYC
 *       provider (e.g., Onfido, Persona) for audit and debugging</li>
 * </ul>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "identity_verifications",
        indexes = {
                @Index(name = "idx_identity_verif_candidate", columnList = "candidate_id"),
                @Index(name = "idx_identity_verif_status",    columnList = "status"),
                @Index(name = "idx_identity_verif_reviewer",  columnList = "reviewer_id"),
        }
)
public class IdentityVerification extends BaseEntity {

    // ── Ownership ─────────────────────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidateProfile;

    // ── Verification Status ────────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private VerificationStatus status = VerificationStatus.PENDING;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    /** The admin or automated system user who reviewed this verification. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    // ── Government ID ──────────────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "gov_id_type", length = 30)
    private GovernmentIdType govIdType;

    /**
     * Government ID number — encrypted by the application service before storage.
     * The raw value is never stored in plaintext in the database.
     */
    @Column(name = "gov_id_number", length = 100)
    private String govIdNumber;

    @Column(name = "gov_id_country", length = 100)
    private String govIdCountry;

    @Column(name = "gov_id_expiry_date")
    private LocalDate govIdExpiryDate;

    // ── Document Uploads (Cloudinary private assets) ──────────────────────────

    @Column(name = "gov_id_front_url")
    private String govIdFrontUrl;

    @Column(name = "gov_id_front_public_id")
    private String govIdFrontPublicId;

    @Column(name = "gov_id_back_url")
    private String govIdBackUrl;

    @Column(name = "gov_id_back_public_id")
    private String govIdBackPublicId;

    // ── Face Verification ─────────────────────────────────────────────────────

    @Column(name = "selfie_url")
    private String selfieUrl;

    @Column(name = "selfie_public_id")
    private String selfiePublicId;

    /**
     * Confidence score from the face matching algorithm (0.00 – 100.00).
     * Set by the external KYC provider or internal face comparison service.
     */
    @Column(name = "face_match_score", precision = 5, scale = 2)
    private BigDecimal faceMatchScore;

    @Column(name = "face_verified", nullable = false)
    @Builder.Default
    private boolean faceVerified = false;

    // ── Submission Tracking ────────────────────────────────────────────────────

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    /** Verification validity — expires after 1 year by default. */
    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "attempt_count", nullable = false)
    @Builder.Default
    private int attemptCount = 0;

    // ── External KYC Provider ─────────────────────────────────────────────────

    /** Unique reference from external KYC provider (Onfido check ID, Persona inquiry ID). */
    @Column(name = "provider_reference_id", length = 255)
    private String providerReferenceId;

    /** Raw JSON response from the external provider for audit and debugging. */
    @Column(name = "provider_result", columnDefinition = "JSONB")
    private String providerResult;

    // ── Lifecycle Helpers ─────────────────────────────────────────────────────

    /** Marks the verification as submitted for review. */
    public void submit() {
        this.status      = VerificationStatus.IN_PROGRESS;
        this.submittedAt = Instant.now();
        this.attemptCount++;
    }

    /** Approves the verification with a 1-year expiry. */
    public void approve(User reviewer) {
        this.status      = VerificationStatus.VERIFIED;
        this.reviewer    = reviewer;
        this.reviewedAt  = Instant.now();
        this.verifiedAt  = Instant.now();
        this.expiresAt   = Instant.now().plusSeconds(365L * 24 * 60 * 60); // 1 year
        this.rejectionReason = null;
    }

    /** Rejects the verification with a mandatory reason. */
    public void reject(User reviewer, String reason) {
        this.status           = VerificationStatus.REJECTED;
        this.reviewer         = reviewer;
        this.reviewedAt       = Instant.now();
        this.rejectionReason  = reason;
    }

    /** Marks the verification as expired. */
    public void expire() {
        this.status = VerificationStatus.EXPIRED;
    }

    /** @return {@code true} if the ID document images have been uploaded. */
    @Transient
    public boolean hasDocumentsUploaded() {
        return govIdFrontUrl != null;
    }

    /** @return {@code true} if the selfie has been uploaded for face matching. */
    @Transient
    public boolean hasSelfieUploaded() {
        return selfieUrl != null;
    }

    /** @return {@code true} if this verification is currently active and valid. */
    @Transient
    public boolean isActivelyVerified() {
        return status == VerificationStatus.VERIFIED
                && (expiresAt == null || expiresAt.isAfter(Instant.now()));
    }
}
