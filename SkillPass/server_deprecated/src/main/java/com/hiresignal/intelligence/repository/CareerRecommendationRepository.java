package com.hiresignal.intelligence.repository;

import com.hiresignal.intelligence.domain.CareerRecommendation;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CareerRecommendationRepository extends SoftDeleteRepository<CareerRecommendation> {

    @Query("SELECT r FROM CareerRecommendation r WHERE r.candidate.id = :candidateId AND r.deletedAt IS NULL ORDER BY r.matchScore DESC")
    List<CareerRecommendation> findByCandidateId(@Param("candidateId") UUID candidateId);
}
