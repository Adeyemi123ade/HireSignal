package com.hiresignal.recruiter.controller;

import com.hiresignal.common.response.ApiResponse;
import com.hiresignal.recruiter.domain.ApplicationStatus;
import com.hiresignal.recruiter.domain.InterviewSchedule;
import com.hiresignal.recruiter.domain.JobOffer;
import com.hiresignal.recruiter.service.PipelineManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller for managing the hiring pipeline and candidate progression.
 */
@RestController
@RequestMapping("/api/v1/recruiters/pipeline")
@RequiredArgsConstructor
@Tag(name = "Hiring Pipeline", description = "Endpoints for managing application stages, interviews, and offers")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
public class PipelineController {

    private final PipelineManagementService pipelineService;

    @PatchMapping("/applications/{applicationId}/status")
    @Operation(summary = "Move a candidate to a new pipeline stage")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @PathVariable UUID applicationId,
            @RequestParam ApplicationStatus status) {
        pipelineService.updateApplicationStatus(applicationId, status);
        return ResponseEntity.ok(ApiResponse.ok("Application status updated", null));
    }

    @PostMapping("/applications/{applicationId}/interviews")
    @Operation(summary = "Schedule an interview for a candidate")
    public ResponseEntity<ApiResponse<Void>> scheduleInterview(
            @PathVariable UUID applicationId,
            @RequestBody InterviewSchedule request) {
        pipelineService.scheduleInterview(applicationId, request);
        return ResponseEntity.ok(ApiResponse.ok("Interview scheduled successfully", null));
    }

    @PostMapping("/applications/{applicationId}/offers")
    @Operation(summary = "Create a job offer for a candidate")
    public ResponseEntity<ApiResponse<Void>> createOffer(
            @PathVariable UUID applicationId,
            @RequestBody JobOffer offer) {
        pipelineService.createOffer(applicationId, offer);
        return ResponseEntity.ok(ApiResponse.ok("Offer created successfully", null));
    }
}
