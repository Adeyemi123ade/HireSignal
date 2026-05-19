package com.hiresignal.recruiter.repository;

import com.hiresignal.common.entity.SoftDeleteRepository;
import com.hiresignal.recruiter.domain.HiringPipeline;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface HiringPipelineRepository extends SoftDeleteRepository<HiringPipeline> {
    Optional<HiringPipeline> findByJobIdAndDeletedAtIsNull(UUID jobId);
}
