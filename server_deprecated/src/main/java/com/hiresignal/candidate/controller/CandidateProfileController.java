package com.hiresignal.candidate.controller;

import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.candidate.dto.CandidateResponse;
import com.hiresignal.candidate.dto.OnboardingRequest;
import com.hiresignal.candidate.service.CandidateOnboardingService;
import com.hiresignal.candidate.service.SkillService;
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

/**
 * REST controller for candidate profile management.
 *
 * <p>Base path: {@code /api/v1/candidates/profile}
 *
 * <p>Handles self-profile view, profile updates, skill management,
 * portfolio links, and the candidate dashboard.
 */
@RestController
@RequestMapping("/api/v1/candidates/profile")
@RequiredArgsConstructor
@Tag(name = "Candidate Profile", description = "Candidate profile management and dashboard")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('CANDIDATE')")
public class CandidateProfileController {

    private final CandidateOnboardingService onboardingService;
    private final SkillService               skillService;

    // ── GET: Dashboard ────────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    @Operation(
            summary = "Get candidate dashboard",
            description = "Returns a compact dashboard view: profile summary, badges, primary skills, and onboarding status."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.Dashboard>> getDashboard(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Dashboard loaded.",
                onboardingService.getDashboard(principal.getUserId())));
    }

    // ── GET: Self Profile ─────────────────────────────────────────────────────

    @GetMapping("/me")
    @Operation(
            summary = "Get own candidate profile",
            description = "Returns the full profile including email, skills, portfolio, and badges."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.Profile>> getSelfProfile(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Profile retrieved.",
                onboardingService.getSelfProfile(principal.getUserId())));
    }

    // ── PATCH: Update Personal Info ───────────────────────────────────────────

    @PatchMapping("/me")
    @Operation(
            summary = "Update candidate profile",
            description = "Partial update of personal information fields. Only provided fields are updated."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.Profile>> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody OnboardingRequest.PersonalInfo request) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Profile updated.",
                onboardingService.updateProfile(principal.getUserId(), request)));
    }

    // ── PATCH: Update Visibility ──────────────────────────────────────────────

    @PatchMapping("/me/visibility")
    @Operation(
            summary = "Update profile visibility settings",
            description = "Updates discovery settings independently of onboarding."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.Profile>> updateVisibility(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody OnboardingRequest.VisibilitySettings request) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Visibility settings updated.",
                onboardingService.updateVisibility(principal.getUserId(), request)));
    }

    // ── GET: Skill Categories ─────────────────────────────────────────────────

    @GetMapping("/skills/categories")
    @Operation(
            summary = "Get skill taxonomy",
            description = "Returns all skill categories with their sub-categories and skills for the selection UI."
    )
    public ResponseEntity<ApiResponse<List<CandidateResponse.SkillCategoryResponse>>> getSkillCategories() {
        return ResponseEntity.ok(ApiResponse.ok(
                "Skill taxonomy loaded.",
                skillService.getAllCategories()));
    }

    // ── GET: Skill Search ─────────────────────────────────────────────────────

    @GetMapping("/skills/search")
    @Operation(
            summary = "Search skills by name",
            description = "Searches active skills using a partial name match. Returns up to 50 results."
    )
    public ResponseEntity<ApiResponse<List<CandidateResponse.SkillSummary>>> searchSkills(
            @RequestParam String q,
            @RequestParam(defaultValue = "20") int limit) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Skills search results.",
                skillService.searchSkills(q, limit)));
    }

    // ── GET: Skills by Category ───────────────────────────────────────────────

    @GetMapping("/skills/categories/{categoryId}")
    @Operation(
            summary = "Get skills by category",
            description = "Returns all active skills in a category, sorted by popularity."
    )
    public ResponseEntity<ApiResponse<List<CandidateResponse.SkillSummary>>> getSkillsByCategory(
            @PathVariable String categoryId) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Category skills loaded.",
                skillService.getSkillsByCategory(java.util.UUID.fromString(categoryId))));
    }
}
