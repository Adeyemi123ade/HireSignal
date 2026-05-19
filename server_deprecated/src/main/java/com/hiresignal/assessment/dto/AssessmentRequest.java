package com.hiresignal.assessment.dto;

import com.hiresignal.assessment.domain.DifficultyLevel;
import com.hiresignal.assessment.domain.QuestionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

/**
 * Request DTOs for assessment management.
 */
public final class AssessmentRequest {

    private AssessmentRequest() {}

    @Value
    @Builder
    @Schema(description = "Request to create or update an assessment")
    public static class CreateUpdate {

        @NotBlank(message = "Title is required")
        @Size(max = 300)
        String title;

        @Size(max = 2000)
        String description;

        @Min(1) @Max(480)
        @Builder.Default
        int durationMinutes = 30;

        @Min(1) @Max(10)
        @Builder.Default
        int maxAttempts = 1;

        @Min(0) @Max(100)
        @Builder.Default
        int passingScore = 70;

        boolean shuffleQuestions;
        boolean shuffleOptions;
        boolean showResults;

        @Size(max = 200)
        String skillDomain;

        @Pattern(regexp = "^(JUNIOR|MID|SENIOR|EXPERT)$")
        String targetLevel;

        boolean webcamRequired;
        boolean fullScreenRequired;

        @Min(1) @Max(100)
        int maxIntegrityViolations;

        @Valid
        List<QuestionEntry> questions;
    }

    @Value
    @Builder
    public static class QuestionEntry {

        @NotNull
        QuestionType questionType;

        @NotBlank
        String questionText;

        String explanation;
        String hint;

        @Builder.Default
        DifficultyLevel difficulty = DifficultyLevel.MEDIUM;

        @Min(1) @Max(100)
        @Builder.Default
        int points = 10;

        int displayOrder;
        Integer timeLimitSeconds;

        Integer videoPrepSeconds;
        Integer videoMaxDuration;
        Integer videoMaxRetakes;

        @Valid
        List<OptionEntry> options;
    }

    @Value
    @Builder
    public static class OptionEntry {

        @NotBlank
        String optionText;

        @NotBlank
        @Size(max = 10)
        String optionKey;

        boolean correct;
        String explanation;
        int displayOrder;
    }

    @Value
    @Builder
    @Schema(description = "Request to generate questions via AI")
    public static class GenerateAiQuestions {

        @NotBlank
        String skillDomain;

        @NotBlank
        String targetLevel;

        @Min(1) @Max(50)
        int questionCount;

        @Schema(description = "Optional specific topics to cover")
        List<String> topics;
    }
}
