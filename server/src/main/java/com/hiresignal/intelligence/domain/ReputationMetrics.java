package com.hiresignal.intelligence.domain;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Quantitative reputation metrics.
 */
@Entity
@Table(name = "reputation_metrics")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReputationMetrics extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidate;

    @Column(name = "integrity_streak", nullable = false)
    private int integrityStreak;

    @Column(name = "total_endorsements", nullable = false)
    private int totalEndorsements;

    @Column(name = "community_score", precision = 5, scale = 2)
    private BigDecimal communityScore;

    @Column(name = "verified_project_count", nullable = false)
    private int verifiedProjectCount;
}
