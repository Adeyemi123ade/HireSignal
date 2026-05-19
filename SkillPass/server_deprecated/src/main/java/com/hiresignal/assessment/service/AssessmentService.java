package com.hiresignal.assessment.service;

import com.hiresignal.assessment.domain.*;
import com.hiresignal.assessment.dto.AssessmentRequest;
import com.hiresignal.assessment.dto.AssessmentResponse;
import com.hiresignal.assessment.mapper.AssessmentMapper;
import com.hiresignal.assessment.repository.AssessmentRepository;
import com.hiresignal.assessment.repository.QuestionRepository;
import com.hiresignal.auth.domain.User;
import com.hiresignal.auth.repository.UserRepository;
import com.hiresignal.common.exception.HireSignalException;
import com.hiresignal.infrastructure.ai.AiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing assessment templates and question generation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final QuestionRepository   questionRepository;
    private final UserRepository       userRepository;
    private final AiService            aiService;

    @Transactional
    public AssessmentResponse.Detail createAssessment(UUID creatorId, AssessmentRequest.CreateUpdate request) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Creator not found"));

        Assessment assessment = Assessment.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .slug(generateSlug(request.getTitle()))
                .durationMinutes(request.getDurationMinutes())
                .maxAttempts(request.getMaxAttempts())
                .passingScore(request.getPassingScore())
                .shuffleQuestions(request.isShuffleQuestions())
                .shuffleOptions(request.isShuffleOptions())
                .showResults(request.isShowResults())
                .skillDomain(request.getSkillDomain())
                .targetLevel(request.getTargetLevel())
                .webcamRequired(request.isWebcamRequired())
                .fullScreenRequired(request.isFullScreenRequired())
                .maxIntegrityViolations(request.getMaxIntegrityViolations())
                .creator(creator)
                .status(AssessmentStatus.DRAFT)
                .build();

        if (request.getQuestions() != null) {
            for (AssessmentRequest.QuestionEntry qReq : request.getQuestions()) {
                Question question = mapQuestionRequest(qReq);
                assessment.addQuestion(question);
            }
        }

        Assessment saved = assessmentRepository.save(assessment);
        log.info("Created assessment: {} (ID: {})", saved.getTitle(), saved.getId());
        return AssessmentMapper.toDetail(saved);
    }

    @Transactional(readOnly = true)
    public List<AssessmentResponse.Summary> getMyAssessments(UUID creatorId) {
        return assessmentRepository.findByCreatorId(creatorId).stream()
                .map(AssessmentMapper::toSummary)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AssessmentResponse.Detail getAssessmentDetail(UUID id) {
        Assessment assessment = assessmentRepository.findById(id)
                .filter(a -> a.getDeletedAt() == null)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "ASSESSMENT_NOT_FOUND", "Assessment not found"));
        return AssessmentMapper.toDetail(assessment);
    }

    @Transactional
    public void publishAssessment(UUID id) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "ASSESSMENT_NOT_FOUND", "Assessment not found"));
        
        if (assessment.getQuestionCount() == 0) {
            throw new HireSignalException(HttpStatus.BAD_REQUEST, "EMPTY_ASSESSMENT", "Cannot publish assessment without questions");
        }
        
        assessment.setStatus(AssessmentStatus.PUBLISHED);
        assessmentRepository.save(assessment);
    }

    // AI Question Generation placeholder (Integration with AiService)
    @Transactional
    public AssessmentResponse.Detail generateAiAssessment(UUID creatorId, AssessmentRequest.GenerateAiQuestions request) {
        log.info("Requesting AI question generation for domain: {} level: {}", request.getSkillDomain(), request.getTargetLevel());
        
        // In a real scenario, we'd call aiService.generateAssessmentQuestions
        // and parse the JSON string back into a CreateUpdate request.
        // For Batch 5 MVP, we'll implement the shell and assume AiService handles the LLM call.
        
        // Mocking the flow:
        // 1. Call AI service asynchronously (or blocking for simple flow)
        // 2. Parse result
        // 3. Create assessment
        
        // For now, this is a placeholder as the requirement says "AI generated questions"
        // Actual implementation depends on the structured JSON returned by AI.
        
        throw new UnsupportedOperationException("AI generation logic is wired to AiService but requires specific parser for structured response");
    }

    private Question mapQuestionRequest(AssessmentRequest.QuestionEntry qReq) {
        Question question = Question.builder()
                .questionType(qReq.getQuestionType())
                .questionText(qReq.getQuestionText())
                .explanation(qReq.getExplanation())
                .hint(qReq.getHint())
                .difficulty(qReq.getDifficulty())
                .points(qReq.getPoints())
                .displayOrder(qReq.getDisplayOrder())
                .timeLimitSeconds(qReq.getTimeLimitSeconds())
                .videoPrepSeconds(qReq.getVideoPrepSeconds())
                .videoMaxDuration(qReq.getVideoMaxDuration())
                .videoMaxRetakes(qReq.getVideoMaxRetakes())
                .requiresAiEvaluation(qReq.getQuestionType() == QuestionType.TECHNICAL || 
                                       qReq.getQuestionType() == QuestionType.BEHAVIORAL || 
                                       qReq.getQuestionType() == QuestionType.VIDEO_RESPONSE)
                .build();

        if (qReq.getOptions() != null) {
            for (AssessmentRequest.OptionEntry oReq : qReq.getOptions()) {
                QuestionOption option = QuestionOption.builder()
                        .optionText(oReq.getOptionText())
                        .optionKey(oReq.getOptionKey())
                        .correct(oReq.isCorrect())
                        .explanation(oReq.getExplanation())
                        .displayOrder(oReq.getDisplayOrder())
                        .build();
                question.addOption(option);
            }
        }
        return question;
    }

    private String generateSlug(String title) {
        return title.toLowerCase().replaceAll("[^a-z0-9]+", "-") + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
