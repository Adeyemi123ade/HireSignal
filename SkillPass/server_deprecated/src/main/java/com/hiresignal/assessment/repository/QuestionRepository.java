package com.hiresignal.assessment.repository;

import com.hiresignal.assessment.domain.Question;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for assessment questions.
 */
@Repository
public interface QuestionRepository extends SoftDeleteRepository<Question> {

    @Query("SELECT q FROM Question q WHERE q.assessment.id = :assessmentId AND q.deletedAt IS NULL ORDER BY q.displayOrder ASC")
    List<Question> findByAssessmentId(@Param("assessmentId") UUID assessmentId);

    @Query("SELECT q FROM Question q LEFT JOIN FETCH q.options WHERE q.assessment.id = :assessmentId AND q.deletedAt IS NULL ORDER BY q.displayOrder ASC")
    List<Question> findByAssessmentIdWithOptions(@Param("assessmentId") UUID assessmentId);
}
