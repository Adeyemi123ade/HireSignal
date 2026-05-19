package com.hiresignal.assessment.controller;

import com.hiresignal.assessment.dto.AssessmentSessionRequest;
import com.hiresignal.assessment.dto.AssessmentSessionResponse;
import com.hiresignal.assessment.service.AssessmentEvaluationService;
import com.hiresignal.assessment.service.AssessmentSessionService;
import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller for candidates to interact with assessment sessions.
 */
@RestController
@RequestMapping("/api/v1/assessment-sessions")
@RequiredArgsConstructor
@Tag(name = "Assessment Session", description = "Endpoints for candidates taking an assessment")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('CANDIDATE')")
public class AssessmentSessionController {

    private final AssessmentSessionService    sessionService;
    private final AssessmentEvaluationService evaluationService;

    @PostMapping("/start/{assessmentId}")
    @Operation(summary = "Start a new assessment session")
    public ResponseEntity<ApiResponse<AssessmentSessionResponse.ActiveSession>> startSession(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID assessmentId,
            @RequestBody AssessmentSessionRequest.StartSession config) {
        return ResponseEntity.ok(ApiResponse.created("Session started",
                sessionService.startSession(principal.getUserId(), assessmentId, config)));
    }

    @GetMapping("/{sessionId}/questions/{index}")
    @Operation(summary = "Get a specific question by its order index in the session")
    public ResponseEntity<ApiResponse<AssessmentSessionResponse.QuestionForCandidate>> getQuestion(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID sessionId,
            @PathVariable int index) {
        return ResponseEntity.ok(ApiResponse.ok("Question retrieved",
                sessionService.getQuestion(principal.getUserId(), sessionId, index)));
    }

    @PostMapping("/{sessionId}/responses")
    @Operation(summary = "Save a response to a question (supports auto-save)")
    public ResponseEntity<ApiResponse<Void>> saveResponse(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID sessionId,
            @Valid @RequestBody AssessmentSessionRequest.SaveResponse request) {
        sessionService.saveResponse(principal.getUserId(), sessionId, request);
        return ResponseEntity.ok(ApiResponse.ok("Response saved", null));
    }

    @PostMapping("/{sessionId}/integrity-events")
    @Operation(summary = "Log an anti-cheat / integrity violation event")
    public ResponseEntity<ApiResponse<Void>> logIntegrityEvent(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID sessionId,
            @RequestBody AssessmentSessionRequest.LogIntegrityEvent request) {
        sessionService.logIntegrityEvent(principal.getUserId(), sessionId, request);
        return ResponseEntity.ok(ApiResponse.ok("Integrity event logged", null));
    }

    @PostMapping("/{sessionId}/submit")
    @Operation(summary = "Submit the assessment session for evaluation")
    public ResponseEntity<ApiResponse<AssessmentSessionResponse.ResultSummary>> submitSession(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID sessionId) {
        return ResponseEntity.ok(ApiResponse.ok("Assessment submitted successfully",
                evaluationService.submitSession(principal.getUserId(), sessionId)));
    }
}
