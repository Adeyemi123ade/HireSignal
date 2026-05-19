package com.hiresignal.assessment.repository;

import com.hiresignal.assessment.domain.AssessmentSession;
import com.hiresignal.assessment.domain.SessionStatus;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for live assessment sessions.
 */
@Repository
public interface AssessmentSessionRepository extends SoftDeleteRepository<AssessmentSession> {

    @Query("SELECT s FROM AssessmentSession s WHERE s.candidate.id = :candidateId AND s.assessment.id = :assessmentId AND s.status IN ('STARTED', 'IN_PROGRESS', 'PAUSED') AND s.deletedAt IS NULL")
    Optional<AssessmentSession> findActiveSession(@Param("candidateId") UUID candidateId, @Param("assessmentId") UUID assessmentId);

    @Query("SELECT s FROM AssessmentSession s WHERE s.candidate.id = :candidateId AND s.deletedAt IS NULL ORDER BY s.createdAt DESC")
    List<AssessmentSession> findByCandidateId(@Param("candidateId") UUID candidateId);

    @Query("SELECT s FROM AssessmentSession s WHERE s.status = 'IN_PROGRESS' AND s.expiresAt < :now AND s.deletedAt IS NULL")
    List<AssessmentSession> findExpiredActiveSessions(@Param("now") Instant now);
    
    @Query("SELECT COUNT(s) FROM AssessmentSession s WHERE s.candidate.id = :candidateId AND s.assessment.id = :assessmentId AND s.deletedAt IS NULL")
    long countAttempts(@Param("candidateId") UUID candidateId, @Param("assessmentId") UUID assessmentId);
}
