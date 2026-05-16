package com.hiresignal.assessment.repository;

import com.hiresignal.assessment.domain.AssessmentInvitation;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for assessment invitations.
 */
@Repository
public interface AssessmentInvitationRepository extends SoftDeleteRepository<AssessmentInvitation> {

    Optional<AssessmentInvitation> findByInvitationTokenAndDeletedAtIsNull(String token);

    @Query("SELECT i FROM AssessmentInvitation i WHERE i.candidate.id = :candidateId AND i.deletedAt IS NULL")
    List<AssessmentInvitation> findByCandidateId(@Param("candidateId") UUID candidateId);

    @Query("SELECT i FROM AssessmentInvitation i WHERE i.inviter.id = :inviterId AND i.deletedAt IS NULL")
    List<AssessmentInvitation> findByInviterId(@Param("inviterId") UUID inviterId);

    boolean existsByAssessmentIdAndCandidateIdAndDeletedAtIsNull(UUID assessmentId, UUID candidateId);
}
