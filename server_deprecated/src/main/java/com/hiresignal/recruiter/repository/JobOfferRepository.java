package com.hiresignal.recruiter.repository;

import com.hiresignal.common.entity.SoftDeleteRepository;
import com.hiresignal.recruiter.domain.JobOffer;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobOfferRepository extends SoftDeleteRepository<JobOffer> {
    Optional<JobOffer> findByApplicationIdAndDeletedAtIsNull(UUID applicationId);
}
