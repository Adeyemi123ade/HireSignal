package com.hiresignal.intelligence.dto;

import com.hiresignal.intelligence.domain.CompetencyLevel;
import com.hiresignal.intelligence.domain.TrustLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTOs for AI Competency and Trust Intelligence.
 */
public final class IntelligenceResponse {

    private IntelligenceResponse() {}

    @Value
    @Builder
    @Schema(description = "Aggregate intelligence profile for a candidate")
    public static class Profile {
        UUID candidateId;
        TrustMetrics trust;
        List<CompetencyMetric> competencies;
        List<RecommendationView> careerRecommendations;
        AIAnalysisSummary topAnalysis;
    }

    @Value
    @Builder
    public static class TrustMetrics {
        BigDecimal compositeScore;
        TrustLevel trustLevel;
        BigDecimal identitySignal;
        BigDecimal assessmentSignal;
        BigDecimal reputationSignal;
        BigDecimal consistencySignal;
        List<String> redFlags;
        Instant lastUpdated;
    }

    @Value
    @Builder
    public static class CompetencyMetric {
        String domain;
        BigDecimal score;
        CompetencyLevel level;
        BigDecimal confidence;
        int assessmentCount;
        BigDecimal industryBenchmark;
    }

    @Value
    @Builder
    public static class AIAnalysisSummary {
        UUID reportId;
        String summary;
        List<String> strengths;
        List<String> areasForGrowth;
        BigDecimal readinessScore;
        BigDecimal percentileRank;
        Instant evaluatedAt;
    }

    @Value
    @Builder
    public static class RecommendationView {
        String suggestedRole;
        BigDecimal matchScore;
        String rationale;
        String marketDemand;
        List<String> missingSkills;
    }

    @Value
    @Builder
    @Schema(description = "Dashboard analytics for recruiter/admin")
    public static class DashboardAnalytics {
        long totalCandidates;
        long verifiedCandidates;
        BigDecimal averageTrustScore;
        List<DomainDistribution> competencyDistribution;
    }

    @Value
    @Builder
    public static class DomainDistribution {
        String domain;
        long candidateCount;
        BigDecimal averageScore;
    }
}
