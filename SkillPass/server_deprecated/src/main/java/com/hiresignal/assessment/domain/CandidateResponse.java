package com.hiresignal.assessment.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

/**
 * A single answer submitted by a candidate.
 */
@Entity
@Table(name = "candidate_responses")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateResponse extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private AssessmentSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_option_id")
    private QuestionOption selectedOption;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "selected_option_ids")
    private String selectedOptionIds; // For multi-select

    @Column(name = "text_response", columnDefinition = "TEXT")
    private String textResponse;

    @Column(name = "is_correct")
    private Boolean correct;

    @Column(name = "points_awarded")
    private Integer pointsAwarded;

    @Column(name = "time_spent_seconds", nullable = false)
    private int timeSpentSeconds;

    @Column(name = "first_answered_at")
    private Instant firstAnsweredAt;

    @Column(name = "last_modified_at")
    private Instant lastModifiedAt;

    @Column(name = "answer_change_count", nullable = false)
    private int answerChangeCount;

    @Column(name = "is_auto_saved", nullable = false)
    private boolean autoSaved;

    @OneToOne(mappedBy = "response", cascade = CascadeType.ALL, orphanRemoval = true)
    private VideoResponse videoResponse;
}
