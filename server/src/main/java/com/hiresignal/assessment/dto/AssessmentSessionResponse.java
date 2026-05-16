package com.hiresignal.assessment.dto;

import com.hiresignal.assessment.domain.QuestionType;
import com.hiresignal.assessment.domain.SessionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTOs for assessment session progress and results.
 */
public final class AssessmentSessionResponse {

    private AssessmentSessionResponse() {}

    @Value
    @Builder
    @Schema(description = "Active session state for the candidate")
    public static class ActiveSession {
        UUID sessionId;
        UUID assessmentId;
        String assessmentTitle;
        SessionStatus status;
        int durationMinutes;
        Instant startedAt;
        Instant expiresAt;
        int remainingSeconds;
        int totalQuestions;
        int currentQuestionIndex;
        List<UUID> questionOrder;
        boolean webcamRequired;
        boolean fullScreenRequired;
    }

    @Value
    @Builder
    @Schema(description = "A single question view for the candidate (stripped of correct answers)")
    public static class QuestionForCandidate {
        UUID id;
        QuestionType questionType;
        String questionText;
        String hint;
        int points;
        Integer timeLimitSeconds;
        Integer videoPrepSeconds;
        Integer videoMaxDuration;
        Integer videoMaxRetakes;
        List<OptionSummary> options;
        
        // Previous response if exists (for resume)
        UUID selectedOptionId;
        String textResponse;
    }

    @Value
    @Builder
    public static class OptionSummary {
        UUID id;
        String optionText;
        String optionKey;
    }

    @Value
    @Builder
    @Schema(description = "Summary of the final result")
    public static class ResultSummary {
        UUID resultId;
        int rawScore;
        int maxScore;
        BigDecimal percentageScore;
        boolean passed;
        int totalQuestions;
        int answeredQuestions;
        int correctAnswers;
        int timeTakenSeconds;
        int integrityViolations;
        boolean flagged;
        String aiCompetencyReport;
        Instant submittedAt;
    }
}
