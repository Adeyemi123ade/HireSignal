package com.hiresignal.recruiter.controller;

import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.common.response.ApiResponse;
import com.hiresignal.recruiter.dto.ApplicationResponse;
import com.hiresignal.recruiter.service.JobApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for candidate job applications.
 */
@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@Tag(name = "Job Applications", description = "Endpoints for applying to jobs and managing applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    @PostMapping("/{jobId}/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Apply for a job posting (Candidate only)")
    public ResponseEntity<ApiResponse<Void>> applyForJob(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID jobId,
            @RequestParam(required = false) String coverLetter) {
        applicationService.applyForJob(principal.getUserId(), jobId, coverLetter);
        return ResponseEntity.ok(ApiResponse.ok("Application submitted successfully", null));
    }

    @GetMapping("/{jobId}/applications")
    @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get all applications for a specific job (Recruiter only)")
    public ResponseEntity<ApiResponse<List<ApplicationResponse>>> getApplications(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID jobId) {
        return ResponseEntity.ok(ApiResponse.ok("Applications retrieved",
                applicationService.getApplicationsForJob(principal.getUserId(), jobId)));
    }
}
