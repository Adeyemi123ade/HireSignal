package com.hiresignal.intelligence.repository;

import com.hiresignal.intelligence.domain.TrustScore;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TrustScoreRepository extends SoftDeleteRepository<TrustScore> {
    Optional<TrustScore> findByCandidateIdAndDeletedAtIsNull(UUID candidateId);
}
