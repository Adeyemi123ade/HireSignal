package com.hiresignal.candidate.domain;

/**
 * Status lifecycle for an identity verification request.
 *
 * <p>State transitions:
 * <pre>
 *   PENDING → IN_PROGRESS → VERIFIED
 *                         → REJECTED
 *   VERIFIED → EXPIRED (TTL-driven)
 * </pre>
 */
public enum VerificationStatus {

    /** Verification submitted but not yet picked up for review. */
    PENDING,

    /** Actively under manual or automated review. */
    IN_PROGRESS,

    /** Verification passed — identity confirmed. */
    VERIFIED,

    /** Verification failed — documents invalid or mismatch detected. */
    REJECTED,

    /** Previously verified but the verification has since expired. */
    EXPIRED;

    /** @return {@code true} if the verification grants full trust to the candidate. */
    public boolean isVerified() {
        return this == VERIFIED;
    }

    /** @return {@code true} if resubmission is allowed. */
    public boolean canResubmit() {
        return this == REJECTED || this == EXPIRED;
    }

    /** @return {@code true} if a review is currently active. */
    public boolean isUnderReview() {
        return this == PENDING || this == IN_PROGRESS;
    }
}
