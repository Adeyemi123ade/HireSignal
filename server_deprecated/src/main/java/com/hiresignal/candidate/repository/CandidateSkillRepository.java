package com.hiresignal.candidate.repository;

import com.hiresignal.candidate.domain.CandidateSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link CandidateSkill} junction entities.
 */
@Repository
public interface CandidateSkillRepository extends JpaRepository<CandidateSkill, UUID> {

    /** Finds all skill entries for a candidate, ordered by primary flag then creation date. */
    @Query("""
            SELECT cs FROM CandidateSkill cs
            JOIN FETCH cs.skill s
            JOIN FETCH s.category
            WHERE cs.candidateProfile.id = :candidateId
              AND cs.deletedAt IS NULL
            ORDER BY cs.primary DESC, cs.createdAt ASC
            """)
    List<CandidateSkill> findByCandidateIdWithSkill(@Param("candidateId") UUID candidateId);

    /** Finds a specific candidate-skill link. */
    Optional<CandidateSkill> findByCandidateProfileIdAndSkillId(UUID candidateId, UUID skillId);

    /** Checks if a candidate already has a specific skill. */
    boolean existsByCandidateProfileIdAndSkillId(UUID candidateId, UUID skillId);

    /** Counts the number of skills for a candidate (max limit enforcement). */
    long countByCandidateProfileIdAndDeletedAtIsNull(UUID candidateId);

    /** Finds primary skills for a candidate (used in profile card rendering). */
    @Query("""
            SELECT cs FROM CandidateSkill cs
            JOIN FETCH cs.skill s
            WHERE cs.candidateProfile.id = :candidateId
              AND cs.primary = TRUE
              AND cs.deletedAt IS NULL
            ORDER BY cs.createdAt ASC
            """)
    List<CandidateSkill> findPrimarySkillsByCandidate(@Param("candidateId") UUID candidateId);
}
