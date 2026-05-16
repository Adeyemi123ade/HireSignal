package com.hiresignal.candidate.repository;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.candidate.domain.CandidateVisibility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link CandidateProfile} entities.
 *
 * <p>Custom queries use JPQL/native SQL for complex filtering.
 * Spring Data Specifications are used in the search service for dynamic predicates.
 */
@Repository
public interface CandidateProfileRepository extends JpaRepository<CandidateProfile, UUID> {

    /** Finds a candidate profile by the owning user's UUID. */
    Optional<CandidateProfile> findByUserId(UUID userId);

    /** Checks whether a profile already exists for the given user. */
    boolean existsByUserId(UUID userId);

    /**
     * Finds publicly discoverable and searchable profiles.
     * Used by the recruiter talent-search feature.
     */
    @Query("""
            SELECT cp FROM CandidateProfile cp
            WHERE cp.deletedAt IS NULL
              AND cp.searchable = TRUE
              AND cp.visibility IN :visibilities
            """)
    Page<CandidateProfile> findSearchableProfiles(
            @Param("visibilities") java.util.List<CandidateVisibility> visibilities,
            Pageable pageable
    );

    /**
     * Finds profiles by identity verification status for admin review queue.
     */
    @Query("""
            SELECT cp FROM CandidateProfile cp
            WHERE cp.deletedAt IS NULL
              AND cp.identityVerified = :verified
            """)
    Page<CandidateProfile> findByIdentityVerified(@Param("verified") boolean verified, Pageable pageable);

    /**
     * Finds a profile with all skills eagerly loaded (avoids N+1 in profile view).
     */
    @Query("""
            SELECT cp FROM CandidateProfile cp
            LEFT JOIN FETCH cp.skills cs
            LEFT JOIN FETCH cs.skill s
            LEFT JOIN FETCH s.category
            WHERE cp.id = :id AND cp.deletedAt IS NULL
            """)
    Optional<CandidateProfile> findByIdWithSkills(@Param("id") UUID id);

    /**
     * Finds a profile with portfolio links eagerly loaded.
     */
    @Query("""
            SELECT cp FROM CandidateProfile cp
            LEFT JOIN FETCH cp.portfolioLinks
            WHERE cp.id = :id AND cp.deletedAt IS NULL
            """)
    Optional<CandidateProfile> findByIdWithPortfolio(@Param("id") UUID id);

    /**
     * Finds a profile with all relationships for the full dashboard view.
     */
    @Query("""
            SELECT DISTINCT cp FROM CandidateProfile cp
            LEFT JOIN FETCH cp.skills cs
            LEFT JOIN FETCH cs.skill s
            LEFT JOIN FETCH cp.badges b
            WHERE cp.user.id = :userId AND cp.deletedAt IS NULL
            """)
    Optional<CandidateProfile> findDashboardProfile(@Param("userId") UUID userId);
}
