package com.hiresignal.intelligence.domain;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Composite trust intelligence score for a candidate.
 */
@Entity
@Table(name = "trust_scores")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrustScore extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidate;

    @Column(name = "composite_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal compositeScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "trust_level", nullable = false, length = 20)
    private TrustLevel trustLevel;

    @Column(name = "identity_signal", nullable = false, precision = 5, scale = 2)
    private BigDecimal identitySignal;

    @Column(name = "assessment_signal", nullable = false, precision = 5, scale = 2)
    private BigDecimal assessmentSignal;

    @Column(name = "reputation_signal", nullable = false, precision = 5, scale = 2)
    private BigDecimal reputationSignal;

    @Column(name = "consistency_signal", nullable = false, precision = 5, scale = 2)
    private BigDecimal consistencySignal;

    @Column(name = "last_computed_at", nullable = false)
    private Instant lastComputedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "flagged_signals")
    private String flaggedSignals; // JSON array of red flags
}
