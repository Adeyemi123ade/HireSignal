package com.hiresignal.assessment.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * An answer option for MCQ or SCENARIO questions.
 */
@Entity
@Table(name = "question_options")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionOption extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "option_text", nullable = false, columnDefinition = "TEXT")
    private String optionText;

    @Column(name = "option_key", nullable = false, length = 10)
    private String optionKey;

    @Column(name = "is_correct", nullable = false)
    private boolean correct;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;
}
