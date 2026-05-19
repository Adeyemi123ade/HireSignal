package com.hiresignal.assessment.repository;

import com.hiresignal.assessment.domain.AssessmentResult;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for final assessment results.
 */
@Repository
public interface AssessmentResultRepository extends SoftDeleteRepository<AssessmentResult> {

    Optional<AssessmentResult> findBySessionIdAndDeletedAtIsNull(UUID sessionId);

    @Query("SELECT r FROM AssessmentResult r WHERE r.candidate.id = :candidateId AND r.deletedAt IS NULL ORDER BY r.createdAt DESC")
    List<AssessmentResult> findByCandidateId(@Param("candidateId") UUID candidateId);

    @Query("SELECT r FROM AssessmentResult r WHERE r.assessment.id = :assessmentId AND r.deletedAt IS NULL")
    List<AssessmentResult> findByAssessmentId(@Param("assessmentId") UUID assessmentId);
}
