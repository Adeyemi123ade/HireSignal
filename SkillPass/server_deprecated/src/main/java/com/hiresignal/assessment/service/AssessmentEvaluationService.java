package com.hiresignal.assessment.service;

import com.hiresignal.assessment.domain.*;
import com.hiresignal.assessment.dto.AssessmentSessionResponse;
import com.hiresignal.assessment.mapper.AssessmentMapper;
import com.hiresignal.assessment.repository.AssessmentResultRepository;
import com.hiresignal.assessment.repository.AssessmentSessionRepository;
import com.hiresignal.assessment.repository.CandidateResponseRepository;
import com.hiresignal.intelligence.service.CompetencyEvaluationService;
import com.hiresignal.common.exception.HireSignalException;
import com.hiresignal.infrastructure.ai.AiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Service for evaluating assessment submissions and computing results.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentEvaluationService {

    private final AssessmentSessionRepository sessionRepository;
    private final CandidateResponseRepository responseRepository;
    private final AssessmentResultRepository  resultRepository;
    private final CompetencyEvaluationService competencyService;
    private final AiService                   aiService;

    @Transactional
    public AssessmentSessionResponse.ResultSummary submitSession(UUID userId, UUID sessionId) {
        AssessmentSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "SESSION_NOT_FOUND", "Session not found"));

        if (!session.getCandidate().getUser().getId().equals(userId)) {
            throw new HireSignalException(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Access denied");
        }

        if (session.getStatus().isTerminal()) {
            return AssessmentMapper.toResultSummary(resultRepository.findBySessionIdAndDeletedAtIsNull(sessionId)
                    .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "RESULT_NOT_FOUND", "Session submitted but result missing")));
        }

        // Finalize session
        session.setStatus(SessionStatus.SUBMITTED);
        session.setSubmittedAt(Instant.now());
        sessionRepository.save(session);

        // Compute static score (MCQs and Scenarios with fixed answers)
        AssessmentResult result = evaluateStaticScore(session);
        
        // Trigger competency evaluation and AI insights
        competencyService.evaluateAssessmentResult(result);
        
        // Trigger AI evaluation for technical/behavioral questions asynchronously
        triggerAiEvaluation(session, result);

        log.info("Assessment session {} submitted and evaluated statically", sessionId);
        return AssessmentMapper.toResultSummary(result);
    }

    private AssessmentResult evaluateStaticScore(AssessmentSession session) {
        List<CandidateResponse> responses = responseRepository.findBySessionId(session.getId());
        
        int rawScore = 0;
        int maxPossible = 0;
        int correctCount = 0;
        int answeredCount = 0;
        
        for (CandidateResponse resp : responses) {
            Question q = resp.getQuestion();
            maxPossible += q.getPoints();
            
            if (q.getQuestionType() == QuestionType.MCQ || q.getQuestionType() == QuestionType.SCENARIO) {
                if (resp.getSelectedOption() != null) {
                    answeredCount++;
                    if (resp.getSelectedOption().isCorrect()) {
                        resp.setCorrect(true);
                        resp.setPointsAwarded(q.getPoints());
                        rawScore += q.getPoints();
                        correctCount++;
                    } else {
                        resp.setCorrect(false);
                        resp.setPointsAwarded(0);
                    }
                }
            } else {
                // Free text or video - pending AI
                if (resp.getTextResponse() != null || resp.getVideoResponse() != null) {
                    answeredCount++;
                }
            }
        }
        
        BigDecimal percentage = maxPossible > 0 
                ? BigDecimal.valueOf(rawScore).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(maxPossible), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        AssessmentResult result = AssessmentResult.builder()
                .session(session)
                .candidate(session.getCandidate())
                .assessment(session.getAssessment())
                .rawScore(rawScore)
                .maxScore(maxPossible)
                .percentageScore(percentage)
                .passed(percentage.compareTo(BigDecimal.valueOf(session.getAssessment().getPassingScore())) >= 0)
                .totalQuestions(session.getAssessment().getQuestionCount())
                .answeredQuestions(answeredCount)
                .correctAnswers(correctCount)
                .timeTakenSeconds((int) Duration.between(session.getStartedAt(), session.getSubmittedAt()).toSeconds())
                .integrityViolations(session.getIntegrityViolations())
                .flagged(session.isFlaggedForReview())
                .aiEvaluated(false)
                .build();
        
        return resultRepository.save(result);
    }

    private void triggerAiEvaluation(AssessmentSession session, AssessmentResult result) {
        // Placeholder for triggering async AI evaluation
        // aiService.evaluateAssessmentResponses(...)
        log.debug("Triggering AI evaluation for session {}", session.getId());
    }
}
