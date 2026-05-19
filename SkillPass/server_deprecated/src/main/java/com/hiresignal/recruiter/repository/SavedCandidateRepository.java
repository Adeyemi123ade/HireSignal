package com.hiresignal.recruiter.repository;

import com.hiresignal.recruiter.domain.SavedCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SavedCandidateRepository extends JpaRepository<SavedCandidate, UUID> {
    List<SavedCandidate> findByRecruiterId(UUID recruiterId);
    boolean existsByRecruiterIdAndCandidateId(UUID recruiterId, UUID candidateId);
    void deleteByRecruiterIdAndCandidateId(UUID recruiterId, UUID candidateId);
}
