package com.hiresignal.assessment.domain;

import com.hiresignal.auth.domain.User;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * Defines an assessment template with its configuration and questions.
 */
@Entity
@Table(name = "assessments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Assessment extends BaseEntity {

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(unique = true, length = 320)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AssessmentStatus status = AssessmentStatus.DRAFT;

    @Column(name = "duration_minutes", nullable = false)
    @Builder.Default
    private int durationMinutes = 30;

    @Column(name = "max_attempts", nullable = false)
    @Builder.Default
    private int maxAttempts = 1;

    @Column(name = "passing_score", nullable = false)
    @Builder.Default
    private int passingScore = 70;

    @Column(name = "shuffle_questions", nullable = false)
    @Builder.Default
    private boolean shuffleQuestions = true;

    @Column(name = "shuffle_options", nullable = false)
    @Builder.Default
    private boolean shuffleOptions = true;

    @Column(name = "show_results", nullable = false)
    @Builder.Default
    private boolean showResults = true;

    @Column(name = "skill_domain", length = 200)
    private String skillDomain;

    @Column(name = "target_level", length = 20)
    private String targetLevel;

    @Column(name = "ai_generated", nullable = false)
    private boolean aiGenerated;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ai_prompt_metadata")
    private String aiPromptMetadata;

    @Column(name = "question_count", nullable = false)
    private int questionCount;

    @Column(name = "webcam_required", nullable = false)
    private boolean webcamRequired;

    @Column(name = "full_screen_required", nullable = false)
    @Builder.Default
    private boolean fullScreenRequired = true;

    @Column(name = "max_integrity_violations", nullable = false)
    @Builder.Default
    private int maxIntegrityViolations = 5;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User creator;

    @OneToMany(mappedBy = "assessment", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    @Builder.Default
    private List<Question> questions = new ArrayList<>();

    public void addQuestion(Question question) {
        questions.add(question);
        question.setAssessment(this);
        this.questionCount = questions.size();
    }
}
