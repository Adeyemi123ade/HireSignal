package com.hiresignal.passport.repository;

import com.hiresignal.common.entity.SoftDeleteRepository;
import com.hiresignal.passport.domain.PublicTalentPassport;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PublicTalentPassportRepository extends SoftDeleteRepository<PublicTalentPassport> {
    Optional<PublicTalentPassport> findBySlugAndDeletedAtIsNull(String slug);
    Optional<PublicTalentPassport> findByCandidateIdAndDeletedAtIsNull(UUID candidateId);
}
