package com.hiresignal.intelligence.repository;

import com.hiresignal.intelligence.domain.ReputationMetrics;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReputationMetricsRepository extends SoftDeleteRepository<ReputationMetrics> {
    Optional<ReputationMetrics> findByCandidateIdAndDeletedAtIsNull(UUID candidateId);
}
