package com.hiresignal.intelligence.repository;

import com.hiresignal.intelligence.domain.AICompetencyReport;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AICompetencyReportRepository extends SoftDeleteRepository<AICompetencyReport> {

    @Query("SELECT r FROM AICompetencyReport r WHERE r.candidate.id = :candidateId AND r.deletedAt IS NULL ORDER BY r.createdAt DESC")
    List<AICompetencyReport> findByCandidateId(@Param("candidateId") UUID candidateId);

    Optional<AICompetencyReport> findFirstByCandidateIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID candidateId);
}
