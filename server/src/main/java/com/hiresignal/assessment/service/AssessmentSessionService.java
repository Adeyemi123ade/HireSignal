package com.hiresignal.assessment.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hiresignal.assessment.domain.*;
import com.hiresignal.assessment.dto.AssessmentSessionRequest;
import com.hiresignal.assessment.dto.AssessmentSessionResponse;
import com.hiresignal.assessment.mapper.AssessmentMapper;
import com.hiresignal.assessment.repository.*;
import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.candidate.repository.CandidateProfileRepository;
import com.hiresignal.common.exception.HireSignalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service managing the candidate's assessment session lifecycle.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentSessionService {

    private final AssessmentRepository        assessmentRepository;
    private final AssessmentSessionRepository sessionRepository;
    private final QuestionRepository          questionRepository;
    private final CandidateResponseRepository responseRepository;
    private final CandidateProfileRepository  candidateProfileRepository;
    private final SessionIntegrityEventRepository integrityRepository;
    private final ObjectMapper                objectMapper;

    @Transactional
    public AssessmentSessionResponse.ActiveSession startSession(UUID userId, UUID assessmentId, AssessmentSessionRequest.StartSession config) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "CANDIDATE_NOT_FOUND", "Candidate profile not found"));

        Assessment assessment = assessmentRepository.findById(assessmentId)
                .filter(a -> a.getStatus() == AssessmentStatus.PUBLISHED)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "ASSESSMENT_NOT_FOUND", "Assessment not found or not published"));

        // Check active session
        sessionRepository.findActiveSession(candidate.getId(), assessmentId)
                .ifPresent(s -> { throw new HireSignalException(HttpStatus.CONFLICT, "SESSION_ALREADY_ACTIVE", "You already have an active session for this assessment"); });

        // Check max attempts
        long attempts = sessionRepository.countAttempts(candidate.getId(), assessmentId);
        if (attempts >= assessment.getMaxAttempts()) {
            throw new HireSignalException(HttpStatus.FORBIDDEN, "MAX_ATTEMPTS_REACHED", "You have reached the maximum number of attempts for this assessment");
        }

        // Randomize question order
        List<Question> questions = questionRepository.findByAssessmentId(assessmentId);
        if (assessment.isShuffleQuestions()) {
            Collections.shuffle(questions);
        }
        List<UUID> order = questions.stream().map(Question::getId).collect(Collectors.toList());

        Instant now = Instant.now();
        AssessmentSession session = AssessmentSession.builder()
                .assessment(assessment)
                .candidate(candidate)
                .status(SessionStatus.STARTED)
                .attemptNumber((int) (attempts + 1))
                .questionOrder(serializeOrder(order))
                .startedAt(now)
                .lastActiveAt(now)
                .expiresAt(now.plusSeconds(assessment.getDurationMinutes() * 60L))
                .webcamEnabled(assessment.isWebcamRequired())
                .browserFingerprint(config.getBrowserFingerprint())
                .userAgent(config.getUserAgent())
                .ipAddress(config.getIpAddress())
                .build();

        AssessmentSession saved = sessionRepository.save(session);
        log.info("Candidate {} started assessment session {}", userId, saved.getId());
        
        return AssessmentMapper.toActiveSession(saved, order);
    }

    @Transactional(readOnly = true)
    public AssessmentSessionResponse.QuestionForCandidate getQuestion(UUID userId, UUID sessionId, int index) {
        AssessmentSession session = getSessionForCandidate(sessionId, userId);
        
        if (session.getStatus().isTerminal()) {
            throw new HireSignalException(HttpStatus.FORBIDDEN, "SESSION_TERMINAL", "This session is already submitted or closed");
        }

        List<UUID> order = deserializeOrder(session.getQuestionOrder());
        if (index < 0 || index >= order.size()) {
            throw new HireSignalException(HttpStatus.BAD_REQUEST, "INVALID_INDEX", "Question index out of bounds");
        }

        UUID questionId = order.get(index);
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "QUESTION_NOT_FOUND", "Question not found"));

        CandidateResponse response = responseRepository.findBySessionIdAndQuestionIdAndDeletedAtIsNull(sessionId, questionId).orElse(null);

        return AssessmentMapper.toQuestionForCandidate(question, response);
    }

    @Transactional
    public void saveResponse(UUID userId, UUID sessionId, AssessmentSessionRequest.SaveResponse req) {
        AssessmentSession session = getSessionForCandidate(sessionId, userId);
        
        if (session.getStatus().isTerminal() || session.isTimedOut()) {
            if (session.isTimedOut()) {
                session.setStatus(SessionStatus.TIMED_OUT);
                sessionRepository.save(session);
            }
            throw new HireSignalException(HttpStatus.FORBIDDEN, "SESSION_INACTIVE", "Session is no longer active");
        }

        Question question = questionRepository.findById(req.getQuestionId())
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "QUESTION_NOT_FOUND", "Question not found"));

        CandidateResponse response = responseRepository.findBySessionIdAndQuestionIdAndDeletedAtIsNull(sessionId, req.getQuestionId())
                .orElseGet(() -> CandidateResponse.builder().session(session).question(question).build());

        if (req.getSelectedOptionId() != null) {
            QuestionOption option = question.getOptions().stream()
                    .filter(o -> o.getId().equals(req.getSelectedOptionId()))
                    .findFirst()
                    .orElseThrow(() -> new HireSignalException(HttpStatus.BAD_REQUEST, "INVALID_OPTION", "Option does not belong to this question"));
            
            if (response.getSelectedOption() != null && !response.getSelectedOption().getId().equals(req.getSelectedOptionId())) {
                response.setAnswerChangeCount(response.getAnswerChangeCount() + 1);
            }
            response.setSelectedOption(option);
            response.setFirstAnsweredAt(response.getFirstAnsweredAt() != null ? response.getFirstAnsweredAt() : Instant.now());
        }

        if (req.getTextResponse() != null) {
            response.setTextResponse(req.getTextResponse());
            response.setFirstAnsweredAt(response.getFirstAnsweredAt() != null ? response.getFirstAnsweredAt() : Instant.now());
        }

        response.setTimeSpentSeconds(response.getTimeSpentSeconds() + req.getTimeSpentSeconds());
        response.setLastModifiedAt(Instant.now());
        response.setAutoSaved(req.isAutoSave());
        
        responseRepository.save(response);
        
        session.setLastActiveAt(Instant.now());
        session.setStatus(SessionStatus.IN_PROGRESS);
        sessionRepository.save(session);
    }

    @Transactional
    public void logIntegrityEvent(UUID userId, UUID sessionId, AssessmentSessionRequest.LogIntegrityEvent req) {
        AssessmentSession session = getSessionForCandidate(sessionId, userId);
        
        SessionIntegrityEvent event = SessionIntegrityEvent.builder()
                .session(session)
                .eventType(req.getEventType())
                .severity(req.getSeverity())
                .questionIndex(req.getQuestionIndex())
                .metadata(req.getMetadata())
                .build();
        
        integrityRepository.save(event);
        
        session.setIntegrityViolations(session.getIntegrityViolations() + 1);
        if (session.getIntegrityViolations() >= session.getAssessment().getMaxIntegrityViolations()) {
            session.setFlaggedForReview(true);
        }
        sessionRepository.save(session);
    }

    private AssessmentSession getSessionForCandidate(UUID sessionId, UUID userId) {
        AssessmentSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "SESSION_NOT_FOUND", "Session not found"));
        
        if (!session.getCandidate().getUser().getId().equals(userId)) {
            throw new HireSignalException(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "You do not have access to this session");
        }
        return session;
    }

    private String serializeOrder(List<UUID> order) {
        try {
            return objectMapper.writeValueAsString(order);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize question order", e);
        }
    }

    private List<UUID> deserializeOrder(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<List<UUID>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize question order", e);
        }
    }
}
