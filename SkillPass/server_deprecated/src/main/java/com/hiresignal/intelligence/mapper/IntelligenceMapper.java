package com.hiresignal.intelligence.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hiresignal.intelligence.domain.*;
import com.hiresignal.intelligence.dto.IntelligenceResponse;
import lombok.experimental.UtilityClass;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for intelligence-related entities and DTOs.
 */
@UtilityClass
public class IntelligenceMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static IntelligenceResponse.TrustMetrics toTrustMetrics(TrustScore score) {
        if (score == null) return null;
        return IntelligenceResponse.TrustMetrics.builder()
                .compositeScore(score.getCompositeScore())
                .trustLevel(score.getTrustLevel())
                .identitySignal(score.getIdentitySignal())
                .assessmentSignal(score.getAssessmentSignal())
                .reputationSignal(score.getReputationSignal())
                .consistencySignal(score.getConsistencySignal())
                .redFlags(parseJsonList(score.getFlaggedSignals()))
                .lastUpdated(score.getLastComputedAt())
                .build();
    }

    public static IntelligenceResponse.CompetencyMetric toCompetencyMetric(CompetencyScore score) {
        return IntelligenceResponse.CompetencyMetric.builder()
                .domain(score.getSkillDomain())
                .score(score.getNormalizedScore())
                .level(score.getCompetencyLevel())
                .confidence(score.getConfidenceScore())
                .assessmentCount(score.getAssessmentCount())
                .industryBenchmark(score.getIndustryBenchmark())
                .build();
    }

    public static IntelligenceResponse.AIAnalysisSummary toAnalysisSummary(AICompetencyReport report) {
        if (report == null) return null;
        return IntelligenceResponse.AIAnalysisSummary.builder()
                .reportId(report.getId())
                .summary(report.getSummary())
                .strengths(parseJsonList(report.getStrengths()))
                .areasForGrowth(parseJsonList(report.getAreasForGrowth()))
                .readinessScore(report.getReadinessScore())
                .percentileRank(report.getPercentileRank())
                .evaluatedAt(report.getCreatedAt())
                .build();
    }

    public static IntelligenceResponse.RecommendationView toRecommendationView(CareerRecommendation rec) {
        return IntelligenceResponse.RecommendationView.builder()
                .suggestedRole(rec.getSuggestedRole())
                .matchScore(rec.getMatchScore())
                .rationale(rec.getRationale())
                .marketDemand(rec.getMarketDemand())
                .missingSkills(parseJsonList(rec.getRequiredSkills()))
                .build();
    }

    private static List<String> parseJsonList(String json) {
        if (json == null || json.isEmpty()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
