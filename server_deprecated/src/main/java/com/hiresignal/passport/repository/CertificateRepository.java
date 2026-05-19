package com.hiresignal.passport.repository;

import com.hiresignal.common.entity.SoftDeleteRepository;
import com.hiresignal.passport.domain.Certificate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CertificateRepository extends SoftDeleteRepository<Certificate> {

    Optional<Certificate> findByVerificationIdAndDeletedAtIsNull(String verificationId);

    @Query("SELECT c FROM Certificate c WHERE c.candidate.id = :candidateId AND c.revoked = false AND c.deletedAt IS NULL ORDER BY c.issueDate DESC")
    List<Certificate> findActiveByCandidateId(@Param("candidateId") UUID candidateId);
}
