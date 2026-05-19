package com.hiresignal.assessment.dto;

import com.hiresignal.assessment.domain.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTOs for assessment views.
 */
public final class AssessmentResponse {

    private AssessmentResponse() {}

    @Value
    @Builder
    @Schema(description = "Detailed assessment template view")
    public static class Detail {
        UUID id;
        String title;
        String description;
        String slug;
        AssessmentStatus status;
        int durationMinutes;
        int maxAttempts;
        int passingScore;
        boolean shuffleQuestions;
        boolean shuffleOptions;
        boolean showResults;
        String skillDomain;
        String targetLevel;
        boolean aiGenerated;
        int questionCount;
        boolean webcamRequired;
        boolean fullScreenRequired;
        int maxIntegrityViolations;
        List<QuestionView> questions;
        Instant createdAt;
    }

    @Value
    @Builder
    public static class Summary {
        UUID id;
        String title;
        String slug;
        AssessmentStatus status;
        int durationMinutes;
        int questionCount;
        String skillDomain;
        String targetLevel;
        Instant createdAt;
    }

    @Value
    @Builder
    public static class QuestionView {
        UUID id;
        QuestionType questionType;
        String questionText;
        String explanation; // Only for recruiter or after submission
        String hint;
        DifficultyLevel difficulty;
        int points;
        int displayOrder;
        Integer timeLimitSeconds;
        Integer videoPrepSeconds;
        Integer videoMaxDuration;
        Integer videoMaxRetakes;
        List<OptionView> options;
    }

    @Value
    @Builder
    public static class OptionView {
        UUID id;
        String optionText;
        String optionKey;
        boolean correct; // Only for recruiter or after submission
        String explanation;
        int displayOrder;
    }
}
