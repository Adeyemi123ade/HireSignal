package com.hiresignal.recruiter.controller;

import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.common.response.ApiResponse;
import com.hiresignal.recruiter.dto.TalentSearchRequest;
import com.hiresignal.recruiter.dto.TalentSummaryResponse;
import com.hiresignal.recruiter.service.TalentDiscoveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller for the recruiter talent discovery engine.
 */
@RestController
@RequestMapping("/api/v1/recruiters/talent")
@RequiredArgsConstructor
@Tag(name = "Talent Explorer", description = "Endpoints for discovering and filtering candidates")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
public class TalentExplorerController {

    private final TalentDiscoveryService discoveryService;

    @PostMapping("/search")
    @Operation(summary = "Search and filter candidates by trust, competency, and identity")
    public ResponseEntity<ApiResponse<Page<TalentSummaryResponse>>> searchTalent(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody TalentSearchRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Talent search results retrieved",
                discoveryService.searchTalent(principal.getUserId(), request)));
    }

    @GetMapping("/candidate/{candidateId}/comparison")
    @Operation(summary = "Get detailed candidate data for comparison engine")
    public ResponseEntity<ApiResponse<Object>> getComparisonData(@PathVariable UUID candidateId) {
        // Placeholder for comparison logic
        return ResponseEntity.ok(ApiResponse.ok("Comparison data retrieved", null));
    }
}
