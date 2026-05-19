package com.hiresignal.assessment.repository;

import com.hiresignal.assessment.domain.Assessment;
import com.hiresignal.assessment.domain.AssessmentStatus;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link Assessment} templates.
 */
@Repository
public interface AssessmentRepository extends SoftDeleteRepository<Assessment> {

    Optional<Assessment> findBySlugAndDeletedAtIsNull(String slug);

    @Query("SELECT a FROM Assessment a WHERE a.status = :status AND a.deletedAt IS NULL")
    List<Assessment> findByStatus(@Param("status") AssessmentStatus status);

    @Query("SELECT a FROM Assessment a WHERE a.creator.id = :creatorId AND a.deletedAt IS NULL")
    List<Assessment> findByCreatorId(@Param("creatorId") UUID creatorId);

    @Query("SELECT a FROM Assessment a WHERE a.skillDomain = :domain AND a.status = 'PUBLISHED' AND a.deletedAt IS NULL")
    List<Assessment> findPublishedByDomain(@Param("domain") String domain);
}
