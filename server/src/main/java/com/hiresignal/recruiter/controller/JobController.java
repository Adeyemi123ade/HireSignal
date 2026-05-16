package com.hiresignal.recruiter.controller;

import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.common.response.ApiResponse;
import com.hiresignal.recruiter.dto.JobRequest;
import com.hiresignal.recruiter.dto.JobResponse;
import com.hiresignal.recruiter.service.JobManagementService;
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
 * Controller for job management and public job views.
 */
@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@Tag(name = "Job Management", description = "Endpoints for creating and viewing job postings")
public class JobController {

    private final JobManagementService jobService;

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a new job posting (Recruiter only)")
    public ResponseEntity<ApiResponse<JobResponse.Detail>> createJob(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody JobRequest.CreateUpdate request) {
        return ResponseEntity.ok(ApiResponse.created("Job created successfully",
                jobService.createJob(principal.getUserId(), request)));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get jobs created by the authenticated recruiter")
    public ResponseEntity<ApiResponse<List<JobResponse.Summary>>> getMyJobs(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("My jobs retrieved",
                jobService.getMyJobs(principal.getUserId())));
    }

    @GetMapping("/public/{slug}")
    @Operation(summary = "Get job details by slug (Public access)")
    public ResponseEntity<ApiResponse<JobResponse.Detail>> getJobPublic(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok("Job details retrieved",
                jobService.getJobDetail(slug)));
    }
}
