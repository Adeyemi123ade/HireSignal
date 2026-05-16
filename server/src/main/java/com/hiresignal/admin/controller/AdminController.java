package com.hiresignal.admin.controller;

import com.hiresignal.admin.domain.ModerationStatus;
import com.hiresignal.admin.dto.AdminDashboardStats;
import com.hiresignal.admin.dto.UserModerationRequest;
import com.hiresignal.admin.service.ModerationService;
import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller for HireSignal platform administration and moderation.
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin System", description = "Endpoints for platform moderation, analytics, and fraud monitoring")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ModerationService moderationService;

    @GetMapping("/stats")
    @Operation(summary = "Get high-level platform analytics dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardStats>> getDashboardStats() {
        // Placeholder for stats aggregation logic
        return ResponseEntity.ok(ApiResponse.ok("Dashboard stats retrieved", null));
    }

    @PostMapping("/users/moderate")
    @Operation(summary = "Suspend or activate a user account")
    public ResponseEntity<ApiResponse<Void>> moderateUser(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody UserModerationRequest request) {
        moderationService.moderateUser(principal.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.ok("User moderation action applied", null));
    }

    @PatchMapping("/cases/{caseId}/status")
    @Operation(summary = "Update status of a moderation case/ticket")
    public ResponseEntity<ApiResponse<Void>> updateCaseStatus(
            @PathVariable UUID caseId,
            @RequestParam ModerationStatus status,
            @RequestParam(required = false) String notes) {
        moderationService.updateCaseStatus(caseId, status, notes);
        return ResponseEntity.ok(ApiResponse.ok("Moderation case updated", null));
    }
}
