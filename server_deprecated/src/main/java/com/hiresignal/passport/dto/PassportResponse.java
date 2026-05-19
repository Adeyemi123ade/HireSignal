package com.hiresignal.passport.dto;

import com.hiresignal.candidate.dto.CandidateResponse;
import com.hiresignal.intelligence.dto.IntelligenceResponse;
import com.hiresignal.passport.domain.PassportVisibility;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTOs for Public Talent Passport and Certificates.
 */
public final class PassportResponse {

    private PassportResponse() {}

    @Value
    @Builder
    @Schema(description = "Full public view of a candidate's talent passport")
    public static class PublicView {
        String slug;
        CandidateInfo candidate;
        IntelligenceResponse.TrustMetrics trust;
        List<IntelligenceResponse.CompetencyMetric> competencies;
        List<CertificateView> certificates;
        List<PortfolioView> portfolio;
        Instant lastUpdated;
    }

    @Value
    @Builder
    public static class CandidateInfo {
        String fullName;
        String headline;
        String bio;
        String country;
        String avatarUrl;
        String githubUrl;
        String linkedinUrl;
        String portfolioUrl;
    }

    @Value
    @Builder
    public static class CertificateView {
        UUID id;
        String title;
        String verificationId;
        String skillDomain;
        String competencyLevel;
        LocalDate issueDate;
        LocalDate expiryDate;
        String pdfUrl;
        String imageUrl;
        String qrCodeUrl;
    }

    @Value
    @Builder
    public static class PortfolioView {
        String title;
        String url;
        String description;
        String linkType;
    }

    @Value
    @Builder
    @Schema(description = "Passport settings for the candidate")
    public static class Settings {
        String slug;
        PassportVisibility visibility;
        boolean showCompetencies;
        boolean showTrustScore;
        boolean showCertificates;
        boolean showPortfolio;
        boolean showExperience;
        boolean showContactInfo;
        int viewCount;
    }
}
