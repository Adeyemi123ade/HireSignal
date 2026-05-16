package com.hiresignal.candidate.repository;

import com.hiresignal.candidate.domain.IdentityVerification;
import com.hiresignal.candidate.domain.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link IdentityVerification} entities.
 */
@Repository
public interface IdentityVerificationRepository extends JpaRepository<IdentityVerification, UUID> {

    /** Finds the most recent verification record for a given candidate. */
    @Query("""
            SELECT iv FROM IdentityVerification iv
            WHERE iv.candidateProfile.id = :candidateId
              AND iv.deletedAt IS NULL
            ORDER BY iv.createdAt DESC
            """)
    List<IdentityVerification> findByCandidateIdOrderByCreatedAtDesc(
            @Param("candidateId") UUID candidateId
    );

    /** Finds the latest active (non-rejected) verification for a candidate. */
    @Query("""
            SELECT iv FROM IdentityVerification iv
            WHERE iv.candidateProfile.id = :candidateId
              AND iv.status NOT IN ('REJECTED')
              AND iv.deletedAt IS NULL
            ORDER BY iv.createdAt DESC
            """)
    Optional<IdentityVerification> findLatestActiveForCandidate(@Param("candidateId") UUID candidateId);

    /** Finds all verifications in a given status for admin review queue. */
    Page<IdentityVerification> findByStatusAndDeletedAtIsNull(VerificationStatus status, Pageable pageable);

    /**
     * Finds all VERIFIED verifications that have expired (for scheduled cleanup jobs).
     */
    @Query("""
            SELECT iv FROM IdentityVerification iv
            WHERE iv.status = 'VERIFIED'
              AND iv.expiresAt < :now
              AND iv.deletedAt IS NULL
            """)
    List<IdentityVerification> findExpiredVerifications(@Param("now") Instant now);

    /** Checks whether a candidate has any pending/in-progress verification. */
    @Query("""
            SELECT COUNT(iv) > 0 FROM IdentityVerification iv
            WHERE iv.candidateProfile.id = :candidateId
              AND iv.status IN ('PENDING', 'IN_PROGRESS')
              AND iv.deletedAt IS NULL
            """)
    boolean hasPendingVerification(@Param("candidateId") UUID candidateId);
}
