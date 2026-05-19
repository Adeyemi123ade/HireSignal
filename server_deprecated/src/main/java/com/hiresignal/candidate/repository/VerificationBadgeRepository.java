package com.hiresignal.candidate.repository;

import com.hiresignal.candidate.domain.VerificationBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link VerificationBadge} entities.
 */
@Repository
public interface VerificationBadgeRepository extends JpaRepository<VerificationBadge, UUID> {

    /** Finds all active badges for a candidate. */
    @Query("""
            SELECT vb FROM VerificationBadge vb
            WHERE vb.candidateProfile.id = :candidateId
              AND vb.active = TRUE
              AND vb.deletedAt IS NULL
            ORDER BY vb.awardedAt ASC
            """)
    List<VerificationBadge> findActiveByCandidateId(@Param("candidateId") UUID candidateId);

    /** Finds a specific badge type for a candidate (for uniqueness check). */
    Optional<VerificationBadge> findByCandidateProfileIdAndBadgeType(UUID candidateId, String badgeType);

    /** Checks if a candidate holds a given badge type. */
    boolean existsByCandidateProfileIdAndBadgeTypeAndActiveTrue(UUID candidateId, String badgeType);
}
