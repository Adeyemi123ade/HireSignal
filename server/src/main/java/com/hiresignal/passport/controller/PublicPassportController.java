package com.hiresignal.passport.controller;

import com.hiresignal.common.response.ApiResponse;
import com.hiresignal.passport.dto.PassportResponse;
import com.hiresignal.passport.service.CertificateService;
import com.hiresignal.passport.service.TalentPassportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Publicly accessible endpoints for talent passports and certificate verification.
 */
@RestController
@RequestMapping("/api/v1/passports/public")
@RequiredArgsConstructor
@Tag(name = "Public Passport", description = "Public profile and certificate verification")
public class PublicPassportController {

    private final TalentPassportService talentPassportService;
    private final CertificateService    certificateService;

    @GetMapping("/{slug}")
    @Operation(summary = "Get a candidate's public talent passport by slug")
    public ResponseEntity<ApiResponse<PassportResponse.PublicView>> getPublicPassport(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok("Public passport retrieved",
                talentPassportService.getPublicPassport(slug)));
    }

    @GetMapping("/verify/{verificationId}")
    @Operation(summary = "Verify a competency certificate by its unique ID")
    public ResponseEntity<ApiResponse<PassportResponse.CertificateView>> verifyCertificate(
            @PathVariable String verificationId) {
        return ResponseEntity.ok(ApiResponse.ok("Certificate verified",
                certificateService.verifyCertificate(verificationId)));
    }
}
