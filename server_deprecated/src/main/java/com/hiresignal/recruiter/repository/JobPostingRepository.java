package com.hiresignal.recruiter.repository;

import com.hiresignal.common.entity.SoftDeleteRepository;
import com.hiresignal.recruiter.domain.JobPosting;
import com.hiresignal.recruiter.domain.JobStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobPostingRepository extends SoftDeleteRepository<JobPosting> {

    @Query("SELECT j FROM JobPosting j WHERE j.recruiter.id = :recruiterId AND j.deletedAt IS NULL ORDER BY j.createdAt DESC")
    List<JobPosting> findByRecruiterId(@Param("recruiterId") UUID recruiterId);

    @Query("SELECT j FROM JobPosting j WHERE j.status = 'OPEN' AND j.deletedAt IS NULL ORDER BY j.createdAt DESC")
    List<JobPosting> findOpenJobs();

    Optional<JobPosting> findBySlugAndDeletedAtIsNull(String slug);
}
