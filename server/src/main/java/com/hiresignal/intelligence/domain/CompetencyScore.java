package com.hiresignal.intelligence.domain;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Normalized score for a specific skill domain.
 */
@Entity
@Table(name = "competency_scores")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompetencyScore extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidate;

    @Column(name = "skill_domain", nullable = false, length = 100)
    private String skillDomain;

    @Column(name = "normalized_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal normalizedScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "competency_level", nullable = false, length = 20)
    private CompetencyLevel competencyLevel;

    @Column(name = "confidence_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal confidenceScore;

    @Column(name = "assessment_count", nullable = false)
    private int assessmentCount;

    @Column(name = "last_evaluated_at", nullable = false)
    private Instant lastEvaluatedAt;

    @Column(name = "industry_benchmark", precision = 5, scale = 2)
    private BigDecimal industryBenchmark;
}
