package com.hiresignal.intelligence.domain;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

/**
 * Detailed AI-generated competency report.
 */
@Entity
@Table(name = "ai_competency_reports")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AICompetencyReport extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidate;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String strengths; // JSON array

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "areas_for_growth", nullable = false)
    private String areasForGrowth; // JSON array

    @Column(name = "technical_analysis", columnDefinition = "TEXT")
    private String technicalAnalysis;

    @Column(name = "behavioral_analysis", columnDefinition = "TEXT")
    private String behavioralAnalysis;

    @Column(name = "percentile_rank", precision = 5, scale = 2)
    private BigDecimal percentileRank;

    @Column(name = "readiness_score", precision = 5, scale = 2)
    private BigDecimal readinessScore;

    @Column(name = "model_version", length = 100)
    private String modelVersion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "evaluation_metadata")
    private String evaluationMetadata;
}
