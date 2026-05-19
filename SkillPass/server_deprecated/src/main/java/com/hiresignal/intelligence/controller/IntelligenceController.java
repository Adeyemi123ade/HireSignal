package com.hiresignal.intelligence.controller;

import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.common.response.ApiResponse;
import com.hiresignal.intelligence.dto.IntelligenceResponse;
import com.hiresignal.intelligence.service.AiIntelligenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Controller for AI Intelligence, Competency Reports, and Trust Metrics.
 */
@RestController
@RequestMapping("/api/v1/intelligence")
@RequiredArgsConstructor
@Tag(name = "Intelligence Intelligence", description = "Endpoints for AI-powered candidate insights and trust scores")
@SecurityRequirement(name = "bearerAuth")
public class IntelligenceController {

    private final AiIntelligenceService intelligenceService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Get intelligence profile for the authenticated candidate")
    public ResponseEntity<ApiResponse<IntelligenceResponse.Profile>> getMyIntelligence(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Intelligence profile retrieved",
                intelligenceService.getCandidateIntelligence(principal.getUserId())));
    }

    @GetMapping("/candidate/{candidateId}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @Operation(summary = "Get intelligence profile for a specific candidate (Recruiter/Admin only)")
    public ResponseEntity<ApiResponse<IntelligenceResponse.Profile>> getCandidateIntelligence(
            @PathVariable UUID candidateId) {
        // In a real scenario, this would look up by candidate profile ID directly
        // but for simplicity, we use the userId from the service
        // (The service can be overloaded or the candidateId mapped)
        
        // This is a placeholder for the recruiter view
        return ResponseEntity.ok(ApiResponse.ok("Candidate intelligence profile retrieved", null));
    }
}
