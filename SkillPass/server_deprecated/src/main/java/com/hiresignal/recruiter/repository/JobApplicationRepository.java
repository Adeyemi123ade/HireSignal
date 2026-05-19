package com.hiresignal.recruiter.repository;

import com.hiresignal.common.entity.SoftDeleteRepository;
import com.hiresignal.recruiter.domain.JobApplication;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JobApplicationRepository extends SoftDeleteRepository<JobApplication> {

    @Query("SELECT a FROM JobApplication a WHERE a.job.id = :jobId AND a.deletedAt IS NULL ORDER BY a.createdAt DESC")
    List<JobApplication> findByJobId(@Param("jobId") UUID jobId);

    @Query("SELECT a FROM JobApplication a WHERE a.candidate.id = :candidateId AND a.deletedAt IS NULL ORDER BY a.createdAt DESC")
    List<JobApplication> findByCandidateId(@Param("candidateId") UUID candidateId);

    boolean existsByJobIdAndCandidateIdAndDeletedAtIsNull(UUID jobId, UUID candidateId);
}
