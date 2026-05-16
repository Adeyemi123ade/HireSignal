package com.hiresignal.candidate.repository;

import com.hiresignal.candidate.domain.PortfolioLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link PortfolioLink} entities.
 */
@Repository
public interface PortfolioLinkRepository extends JpaRepository<PortfolioLink, UUID> {

    /** Finds all portfolio links for a candidate, ordered by display_order. */
    @Query("""
            SELECT pl FROM PortfolioLink pl
            WHERE pl.candidateProfile.id = :candidateId
              AND pl.deletedAt IS NULL
            ORDER BY pl.displayOrder ASC, pl.createdAt ASC
            """)
    List<PortfolioLink> findByCandidateIdOrdered(@Param("candidateId") UUID candidateId);

    Optional<PortfolioLink> findByIdAndCandidateProfileId(UUID id, UUID candidateId);

    long countByCandidateProfileIdAndDeletedAtIsNull(UUID candidateId);
}
