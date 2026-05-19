package com.hiresignal.candidate.controller;

import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.candidate.dto.CandidateResponse;
import com.hiresignal.candidate.dto.VerificationRequest;
import com.hiresignal.candidate.service.IdentityVerificationService;
import com.hiresignal.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * REST controller for identity verification operations.
 *
 * <p>Base path: {@code /api/v1/candidates/verification}
 *
 * <p>Handles document upload, submission for review, and status retrieval.
 * Admin review endpoints are under the same path but guarded by ADMIN role.
 */
@RestController
@RequestMapping("/api/v1/candidates/verification")
@RequiredArgsConstructor
@Tag(name = "Identity Verification", description = "Candidate KYC and identity verification")
@SecurityRequirement(name = "bearerAuth")
public class IdentityVerificationController {

    private final IdentityVerificationService verificationService;

    // ── GET: Verification Status ──────────────────────────────────────────────

    @GetMapping("/status")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(
            summary = "Get verification status",
            description = "Returns the current identity verification status and document upload progress."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.VerificationStatusResponse>> getStatus(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Verification status retrieved.",
                verificationService.getVerificationStatus(principal.getUserId())));
    }

    // ── POST: Initiate Verification ───────────────────────────────────────────

    @PostMapping("/initiate")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(
            summary = "Initiate identity verification",
            description = "Creates a new verification request with government ID metadata. "
                    + "Document upload follows separately."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.VerificationStatusResponse>> initiate(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody VerificationRequest.SubmitVerification request) {

        return ResponseEntity.ok(ApiResponse.created(
                "Verification initiated. Please upload your ID documents.",
                verificationService.initiateVerification(principal.getUserId(), request)));
    }

    // ── POST: Upload ID Document ──────────────────────────────────────────────

    @PostMapping(
            value = "/{verificationId}/documents",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(
            summary = "Upload government ID document",
            description = "Uploads the front (required) and optionally back side of the government ID. "
                    + "Accepted formats: JPEG, PNG, PDF (max 10MB)."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.VerificationStatusResponse>> uploadDocument(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID verificationId,
            @RequestPart("front") MultipartFile frontImage,
            @RequestPart(value = "back", required = false) MultipartFile backImage) {

        return ResponseEntity.ok(ApiResponse.ok(
                "ID document uploaded successfully.",
                verificationService.uploadIdDocument(
                        principal.getUserId(), verificationId, frontImage, backImage)));
    }

    // ── POST: Upload Selfie ────────────────────────────────────────────────────

    @PostMapping(
            value = "/{verificationId}/selfie",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(
            summary = "Upload selfie for face verification",
            description = "Uploads a selfie photo to be matched against the government ID. "
                    + "Accepted formats: JPEG, PNG (max 5MB)."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.VerificationStatusResponse>> uploadSelfie(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID verificationId,
            @RequestPart("selfie") MultipartFile selfie) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Selfie uploaded successfully.",
                verificationService.uploadSelfie(principal.getUserId(), verificationId, selfie)));
    }

    // ── POST: Submit for Review ───────────────────────────────────────────────

    @PostMapping("/{verificationId}/submit")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(
            summary = "Submit verification for review",
            description = "Submits the completed verification for admin or automated review. "
                    + "Both ID document and selfie must be uploaded first."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.VerificationStatusResponse>> submitForReview(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID verificationId) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Verification submitted for review. You will be notified of the outcome.",
                verificationService.submitForReview(principal.getUserId(), verificationId)));
    }

    // ── POST: Admin Review ────────────────────────────────────────────────────

    @PostMapping("/{verificationId}/review")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "[Admin] Review a verification request",
            description = "Approves or rejects a pending identity verification. "
                    + "On approval, the candidate is marked verified and a badge is awarded."
    )
    public ResponseEntity<ApiResponse<CandidateResponse.VerificationStatusResponse>> review(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID verificationId,
            @Valid @RequestBody VerificationRequest.ReviewDecision decision) {

        return ResponseEntity.ok(ApiResponse.ok(
                "Verification reviewed.",
                verificationService.reviewVerification(
                        principal.getUserId(), verificationId, decision)));
    }
}
