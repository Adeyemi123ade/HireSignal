package com.hiresignal.intelligence.repository;

import com.hiresignal.intelligence.domain.CompetencyScore;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompetencyScoreRepository extends SoftDeleteRepository<CompetencyScore> {

    @Query("SELECT s FROM CompetencyScore s WHERE s.candidate.id = :candidateId AND s.deletedAt IS NULL")
    List<CompetencyScore> findByCandidateId(@Param("candidateId") UUID candidateId);

    Optional<CompetencyScore> findByCandidateIdAndSkillDomainAndDeletedAtIsNull(UUID candidateId, String domain);
}
