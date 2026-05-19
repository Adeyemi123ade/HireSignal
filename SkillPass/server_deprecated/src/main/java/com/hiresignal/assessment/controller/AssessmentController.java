package com.hiresignal.assessment.controller;

import com.hiresignal.assessment.dto.AssessmentRequest;
import com.hiresignal.assessment.dto.AssessmentResponse;
import com.hiresignal.assessment.service.AssessmentService;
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

import java.util.List;
import java.util.UUID;

/**
 * Controller for managing assessment templates.
 * Accessible by Recruiters and Admins.
 */
@RestController
@RequestMapping("/api/v1/assessments")
@RequiredArgsConstructor
@Tag(name = "Assessment Management", description = "Endpoints for creating and managing assessment templates")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
public class AssessmentController {

    private final AssessmentService assessmentService;

    @PostMapping
    @Operation(summary = "Create a new assessment template")
    public ResponseEntity<ApiResponse<AssessmentResponse.Detail>> createAssessment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AssessmentRequest.CreateUpdate request) {
        return ResponseEntity.ok(ApiResponse.created("Assessment created successfully",
                assessmentService.createAssessment(principal.getUserId(), request)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get all assessments created by the authenticated user")
    public ResponseEntity<ApiResponse<List<AssessmentResponse.Summary>>> getMyAssessments(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Assessments retrieved",
                assessmentService.getMyAssessments(principal.getUserId())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get detailed view of an assessment template")
    public ResponseEntity<ApiResponse<AssessmentResponse.Detail>> getAssessmentDetail(
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok("Assessment details retrieved",
                assessmentService.getAssessmentDetail(id)));
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "Publish an assessment template to make it live")
    public ResponseEntity<ApiResponse<Void>> publishAssessment(@PathVariable UUID id) {
        assessmentService.publishAssessment(id);
        return ResponseEntity.ok(ApiResponse.ok("Assessment published successfully", null));
    }

    @PostMapping("/generate-ai")
    @Operation(summary = "Generate a draft assessment using AI")
    public ResponseEntity<ApiResponse<AssessmentResponse.Detail>> generateAiAssessment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AssessmentRequest.GenerateAiQuestions request) {
        return ResponseEntity.ok(ApiResponse.ok("AI assessment generation initiated",
                assessmentService.generateAiAssessment(principal.getUserId(), request)));
    }
}
