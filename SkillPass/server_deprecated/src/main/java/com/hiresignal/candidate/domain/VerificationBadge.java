package com.hiresignal.candidate.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Trust badge awarded to a candidate upon completing a verification milestone.
 *
 * <p>Badges are displayed publicly on the candidate profile to signal credibility
 * to recruiters. The uniqueness constraint ensures one badge per type per candidate.
 *
 * <p>Supported badge types:
 * <ul>
 *   <li>{@code IDENTITY_VERIFIED} — Government ID + face check passed</li>
 *   <li>{@code EMAIL_VERIFIED}    — Email address verified</li>
 *   <li>{@code PHONE_VERIFIED}    — Phone number verified via OTP</li>
 *   <li>{@code PROFILE_COMPLETE}  — Completion score reached 80%+</li>
 *   <li>{@code SKILL_ASSESSED}    — At least one skill test completed</li>
 * </ul>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "verification_badges",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_verification_badge",
                columnNames = {"candidate_id", "badge_type"}
        ),
        indexes = {
                @Index(name = "idx_verification_badges_candidate", columnList = "candidate_id"),
                @Index(name = "idx_verification_badges_active",    columnList = "is_active"),
        }
)
public class VerificationBadge extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidateProfile;

    /** Badge type code (e.g., IDENTITY_VERIFIED). Unique per candidate. */
    @Column(name = "badge_type", nullable = false, length = 50)
    private String badgeType;

    /** Human-readable badge label displayed on the UI. */
    @Column(name = "badge_label", nullable = false, length = 100)
    private String badgeLabel;

    @Column(name = "awarded_at", nullable = false)
    @Builder.Default
    private Instant awardedAt = Instant.now();

    /** Optional expiry — null means the badge is permanent. */
    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    /**
     * Arbitrary metadata for the badge (e.g., verification ID reference, score).
     * Stored as a JSONB string for flexibility.
     */
    @Column(name = "metadata", columnDefinition = "JSONB")
    private String metadata;

    // ── Well-known badge type constants ──────────────────────────────────────

    public static final String TYPE_IDENTITY_VERIFIED = "IDENTITY_VERIFIED";
    public static final String TYPE_EMAIL_VERIFIED    = "EMAIL_VERIFIED";
    public static final String TYPE_PHONE_VERIFIED    = "PHONE_VERIFIED";
    public static final String TYPE_PROFILE_COMPLETE  = "PROFILE_COMPLETE";
    public static final String TYPE_SKILL_ASSESSED    = "SKILL_ASSESSED";

    // ── Factory methods ───────────────────────────────────────────────────────

    public static VerificationBadge identityVerified(CandidateProfile candidate, Instant expiresAt) {
        return VerificationBadge.builder()
                .candidateProfile(candidate)
                .badgeType(TYPE_IDENTITY_VERIFIED)
                .badgeLabel("Identity Verified")
                .awardedAt(Instant.now())
                .expiresAt(expiresAt)
                .active(true)
                .build();
    }

    public static VerificationBadge emailVerified(CandidateProfile candidate) {
        return VerificationBadge.builder()
                .candidateProfile(candidate)
                .badgeType(TYPE_EMAIL_VERIFIED)
                .badgeLabel("Email Verified")
                .awardedAt(Instant.now())
                .active(true)
                .build();
    }

    public static VerificationBadge profileComplete(CandidateProfile candidate) {
        return VerificationBadge.builder()
                .candidateProfile(candidate)
                .badgeType(TYPE_PROFILE_COMPLETE)
                .badgeLabel("Profile Complete")
                .awardedAt(Instant.now())
                .active(true)
                .build();
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    /** @return {@code true} if the badge is currently valid (not expired). */
    @Transient
    public boolean isValid() {
        return active && (expiresAt == null || expiresAt.isAfter(Instant.now()));
    }

    /** Revokes this badge. */
    public void revoke() {
        this.active = false;
    }
}
