package com.hiresignal.assessment.domain;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Final result of a completed assessment session.
 */
@Entity
@Table(name = "assessment_results")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentResult extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private AssessmentSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    @Column(name = "raw_score", nullable = false)
    private int rawScore;

    @Column(name = "max_score", nullable = false)
    private int maxScore;

    @Column(name = "percentage_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentageScore;

    @Column(nullable = false)
    private boolean passed;

    @Column(name = "mcq_score")
    private Integer mcqScore;

    @Column(name = "scenario_score")
    private Integer scenarioScore;

    @Column(name = "technical_score")
    private Integer technicalScore;

    @Column(name = "behavioral_score")
    private Integer behavioralScore;

    @Column(name = "video_score")
    private Integer videoScore;

    @Column(name = "total_questions", nullable = false)
    private int totalQuestions;

    @Column(name = "answered_questions", nullable = false)
    private int answeredQuestions;

    @Column(name = "correct_answers", nullable = false)
    private int correctAnswers;

    @Column(name = "time_taken_seconds", nullable = false)
    private int timeTakenSeconds;

    @Column(name = "integrity_violations", nullable = false)
    private int integrityViolations;

    @Column(name = "integrity_score", precision = 5, scale = 2)
    private BigDecimal integrityScore;

    @Column(nullable = false)
    private boolean flagged;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ai_competency_report")
    private String aiCompetencyReport;

    @Column(name = "ai_evaluated", nullable = false)
    private boolean aiEvaluated;

    @Column(name = "released_to_recruiter", nullable = false)
    private boolean releasedToRecruiter;

    @Column(name = "released_at")
    private Instant releasedAt;
}
