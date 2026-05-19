package com.hiresignal.recruiter.repository;

import com.hiresignal.common.entity.SoftDeleteRepository;
import com.hiresignal.recruiter.domain.RecruiterProfile;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecruiterProfileRepository extends SoftDeleteRepository<RecruiterProfile> {
    Optional<RecruiterProfile> findByUserIdAndDeletedAtIsNull(UUID userId);
}
