package com.hiresignal.intelligence.domain;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

/**
 * AI-suggested career path recommendations.
 */
@Entity
@Table(name = "career_recommendations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CareerRecommendation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidate;

    @Column(name = "suggested_role", nullable = false, length = 200)
    private String suggestedRole;

    @Column(name = "match_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal matchScore;

    @Column(columnDefinition = "TEXT")
    private String rationale;

    @Column(name = "market_demand", length = 20)
    private String marketDemand; // HIGH, MEDIUM, LOW

    @Column(name = "salary_range_est", length = 100)
    private String salaryRangeEst;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "required_skills")
    private String requiredSkills; // JSON list of skills
}
