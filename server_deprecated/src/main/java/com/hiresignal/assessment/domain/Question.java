package com.hiresignal.assessment.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * A single question within an assessment.
 */
@Entity
@Table(name = "questions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Question extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false, length = 20)
    private QuestionType questionType;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(columnDefinition = "TEXT")
    private String hint;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private DifficultyLevel difficulty = DifficultyLevel.MEDIUM;

    @Column(nullable = false)
    @Builder.Default
    private int points = 10;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "time_limit_seconds")
    private Integer timeLimitSeconds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private QuestionSource source = QuestionSource.HUMAN_AUTHORED;

    @Column(name = "ai_model_version", length = 100)
    private String aiModelVersion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ai_generation_metadata")
    private String aiGenerationMetadata;

    @Column(name = "video_prep_seconds")
    private Integer videoPrepSeconds;

    @Column(name = "video_max_duration")
    private Integer videoMaxDuration;

    @Column(name = "video_max_retakes")
    @Builder.Default
    private Integer videoMaxRetakes = 2;

    @Column(name = "requires_ai_evaluation", nullable = false)
    private boolean requiresAiEvaluation;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    @Builder.Default
    private List<QuestionOption> options = new ArrayList<>();

    public void addOption(QuestionOption option) {
        options.add(option);
        option.setQuestion(this);
    }
}
