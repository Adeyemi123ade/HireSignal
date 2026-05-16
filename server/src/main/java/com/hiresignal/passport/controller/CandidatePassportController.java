package com.hiresignal.passport.controller;

import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.common.response.ApiResponse;
import com.hiresignal.passport.dto.PassportResponse;
import com.hiresignal.passport.dto.PassportUpdateRequest;
import com.hiresignal.passport.service.TalentPassportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Candidate-facing endpoints for managing their own talent passport.
 */
@RestController
@RequestMapping("/api/v1/passports/me")
@RequiredArgsConstructor
@Tag(name = "My Passport", description = "Management of personal talent passport")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('CANDIDATE')")
public class CandidatePassportController {

    private final TalentPassportService talentPassportService;

    @GetMapping
    @Operation(summary = "Get current passport settings")
    public ResponseEntity<ApiResponse<PassportResponse.Settings>> getMySettings(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Passport settings retrieved",
                talentPassportService.getSettings(principal.getUserId())));
    }

    @PatchMapping
    @Operation(summary = "Update passport visibility and settings")
    public ResponseEntity<ApiResponse<PassportResponse.Settings>> updateSettings(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PassportUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Passport settings updated",
                talentPassportService.updateSettings(principal.getUserId(), request)));
    }
}
