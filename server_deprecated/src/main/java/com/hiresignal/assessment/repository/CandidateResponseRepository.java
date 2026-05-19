package com.hiresignal.assessment.repository;

import com.hiresignal.assessment.domain.CandidateResponse;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for candidate responses.
 */
@Repository
public interface CandidateResponseRepository extends SoftDeleteRepository<CandidateResponse> {

    @Query("SELECT r FROM CandidateResponse r WHERE r.session.id = :sessionId AND r.deletedAt IS NULL")
    List<CandidateResponse> findBySessionId(@Param("sessionId") UUID sessionId);

    Optional<CandidateResponse> findBySessionIdAndQuestionIdAndDeletedAtIsNull(UUID sessionId, UUID questionId);

    @Query("SELECT COUNT(r) FROM CandidateResponse r WHERE r.session.id = :sessionId AND r.textResponse IS NOT NULL AND r.deletedAt IS NULL")
    long countAnsweredQuestions(@Param("sessionId") UUID sessionId);
}
