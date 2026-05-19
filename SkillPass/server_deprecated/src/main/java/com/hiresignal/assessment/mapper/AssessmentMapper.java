package com.hiresignal.assessment.mapper;

import com.hiresignal.assessment.domain.*;
import com.hiresignal.assessment.dto.*;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Mapper for assessment-related entities and DTOs.
 */
@UtilityClass
public class AssessmentMapper {

    // ── Assessment ────────────────────────────────────────────────────────────

    public static AssessmentResponse.Detail toDetail(Assessment assessment) {
        return AssessmentResponse.Detail.builder()
                .id(assessment.getId())
                .title(assessment.getTitle())
                .description(assessment.getDescription())
                .slug(assessment.getSlug())
                .status(assessment.getStatus())
                .durationMinutes(assessment.getDurationMinutes())
                .maxAttempts(assessment.getMaxAttempts())
                .passingScore(assessment.getPassingScore())
                .shuffleQuestions(assessment.isShuffleQuestions())
                .shuffleOptions(assessment.isShuffleOptions())
                .showResults(assessment.isShowResults())
                .skillDomain(assessment.getSkillDomain())
                .targetLevel(assessment.getTargetLevel())
                .aiGenerated(assessment.isAiGenerated())
                .questionCount(assessment.getQuestionCount())
                .webcamRequired(assessment.isWebcamRequired())
                .fullScreenRequired(assessment.isFullScreenRequired())
                .maxIntegrityViolations(assessment.getMaxIntegrityViolations())
                .questions(toQuestionViews(assessment.getQuestions(), true))
                .createdAt(assessment.getCreatedAt())
                .build();
    }

    public static AssessmentResponse.Summary toSummary(Assessment assessment) {
        return AssessmentResponse.Summary.builder()
                .id(assessment.getId())
                .title(assessment.getTitle())
                .slug(assessment.getSlug())
                .status(assessment.getStatus())
                .durationMinutes(assessment.getDurationMinutes())
                .questionCount(assessment.getQuestionCount())
                .skillDomain(assessment.getSkillDomain())
                .targetLevel(assessment.getTargetLevel())
                .createdAt(assessment.getCreatedAt())
                .build();
    }

    // ── Question ─────────────────────────────────────────────────────────────

    public static List<AssessmentResponse.QuestionView> toQuestionViews(List<Question> questions, boolean includeCorrect) {
        if (questions == null) return Collections.emptyList();
        return questions.stream()
                .map(q -> toQuestionView(q, includeCorrect))
                .collect(Collectors.toList());
    }

    public static AssessmentResponse.QuestionView toQuestionView(Question q, boolean includeCorrect) {
        return AssessmentResponse.QuestionView.builder()
                .id(q.getId())
                .questionType(q.getQuestionType())
                .questionText(q.getQuestionText())
                .explanation(includeCorrect ? q.getExplanation() : null)
                .hint(q.getHint())
                .difficulty(q.getDifficulty())
                .points(q.getPoints())
                .displayOrder(q.getDisplayOrder())
                .timeLimitSeconds(q.getTimeLimitSeconds())
                .videoPrepSeconds(q.getVideoPrepSeconds())
                .videoMaxDuration(q.getVideoMaxDuration())
                .videoMaxRetakes(q.getVideoMaxRetakes())
                .options(toOptionViews(q.getOptions(), includeCorrect))
                .build();
    }

    public static AssessmentSessionResponse.QuestionForCandidate toQuestionForCandidate(Question q, CandidateResponse previousResponse) {
        return AssessmentSessionResponse.QuestionForCandidate.builder()
                .id(q.getId())
                .questionType(q.getQuestionType())
                .questionText(q.getQuestionText())
                .hint(q.getHint())
                .points(q.getPoints())
                .timeLimitSeconds(q.getTimeLimitSeconds())
                .videoPrepSeconds(q.getVideoPrepSeconds())
                .videoMaxDuration(q.getVideoMaxDuration())
                .videoMaxRetakes(q.getVideoMaxRetakes())
                .options(toOptionSummaries(q.getOptions()))
                .selectedOptionId(previousResponse != null && previousResponse.getSelectedOption() != null ? previousResponse.getSelectedOption().getId() : null)
                .textResponse(previousResponse != null ? previousResponse.getTextResponse() : null)
                .build();
    }

    // ── Option ───────────────────────────────────────────────────────────────

    public static List<AssessmentResponse.OptionView> toOptionViews(List<QuestionOption> options, boolean includeCorrect) {
        if (options == null) return Collections.emptyList();
        return options.stream()
                .map(o -> toOptionView(o, includeCorrect))
                .collect(Collectors.toList());
    }

    public static AssessmentResponse.OptionView toOptionView(QuestionOption o, boolean includeCorrect) {
        return AssessmentResponse.OptionView.builder()
                .id(o.getId())
                .optionText(o.getOptionText())
                .optionKey(o.getOptionKey())
                .correct(includeCorrect && o.isCorrect())
                .explanation(includeCorrect ? o.getExplanation() : null)
                .displayOrder(o.getDisplayOrder())
                .build();
    }

    public static List<AssessmentSessionResponse.OptionSummary> toOptionSummaries(List<QuestionOption> options) {
        if (options == null) return Collections.emptyList();
        return options.stream()
                .map(o -> AssessmentSessionResponse.OptionSummary.builder()
                        .id(o.getId())
                        .optionText(o.getOptionText())
                        .optionKey(o.getOptionKey())
                        .build())
                .collect(Collectors.toList());
    }

    // ── Session ──────────────────────────────────────────────────────────────

    public static AssessmentSessionResponse.ActiveSession toActiveSession(AssessmentSession session, List<UUID> order) {
        long remaining = 0;
        if (session.getExpiresAt() != null) {
            remaining = Math.max(0, Duration.between(Instant.now(), session.getExpiresAt()).toSeconds());
        }

        return AssessmentSessionResponse.ActiveSession.builder()
                .sessionId(session.getId())
                .assessmentId(session.getAssessment().getId())
                .assessmentTitle(session.getAssessment().getTitle())
                .status(session.getStatus())
                .durationMinutes(session.getAssessment().getDurationMinutes())
                .startedAt(session.getStartedAt())
                .expiresAt(session.getExpiresAt())
                .remainingSeconds((int) remaining)
                .totalQuestions(session.getAssessment().getQuestionCount())
                .currentQuestionIndex(session.getLastSavedQuestionIndex())
                .questionOrder(order)
                .webcamRequired(session.getAssessment().isWebcamRequired())
                .fullScreenRequired(session.getAssessment().isFullScreenRequired())
                .build();
    }

    // ── Result ───────────────────────────────────────────────────────────────

    public static AssessmentSessionResponse.ResultSummary toResultSummary(AssessmentResult result) {
        return AssessmentSessionResponse.ResultSummary.builder()
                .resultId(result.getId())
                .rawScore(result.getRawScore())
                .maxScore(result.getMaxScore())
                .percentageScore(result.getPercentageScore())
                .passed(result.isPassed())
                .totalQuestions(result.getTotalQuestions())
                .answeredQuestions(result.getAnsweredQuestions())
                .correctAnswers(result.getCorrectAnswers())
                .timeTakenSeconds(result.getTimeTakenSeconds())
                .integrityViolations(result.getIntegrityViolations())
                .flagged(result.isFlagged())
                .aiCompetencyReport(result.getAiCompetencyReport())
                .submittedAt(result.getSession().getSubmittedAt())
                .build();
    }
}
