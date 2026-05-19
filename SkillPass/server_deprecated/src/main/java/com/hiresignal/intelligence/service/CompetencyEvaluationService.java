package com.hiresignal.intelligence.service;

import com.hiresignal.assessment.domain.AssessmentResult;
import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.infrastructure.ai.AiService;
import com.hiresignal.intelligence.domain.*;
import com.hiresignal.intelligence.repository.AICompetencyReportRepository;
import com.hiresignal.intelligence.repository.CareerRecommendationRepository;
import com.hiresignal.intelligence.repository.CompetencyScoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

/**
 * Service for processing assessment results into competency insights.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompetencyEvaluationService {

    private final CompetencyScoreRepository     competencyRepository;
    private final AICompetencyReportRepository  reportRepository;
    private final CareerRecommendationRepository careerRepository;
    private final AiService                      aiService;

    @Transactional
    public void evaluateAssessmentResult(AssessmentResult result) {
        CandidateProfile candidate = result.getCandidate();
        String domain = result.getAssessment().getSkillDomain();

        log.info("Evaluating competency for candidate {} in domain {}", candidate.getId(), domain);

        // 1. Update Competency Score
        updateDomainScore(candidate, domain, result.getPercentageScore());

        // 2. Generate/Update AI Competency Report
        // In Batch 6 MVP, we'll implement the shell that triggers the AI evaluation.
        generateAiReport(candidate, result);
    }

    private void updateDomainScore(CandidateProfile candidate, String domain, BigDecimal assessmentScore) {
        CompetencyScore score = competencyRepository.findByCandidateIdAndSkillDomainAndDeletedAtIsNull(candidate.getId(), domain)
                .orElse(CompetencyScore.builder()
                        .candidate(candidate)
                        .skillDomain(domain)
                        .assessmentCount(0)
                        .build());

        // Simple moving average for now
        int count = score.getAssessmentCount();
        BigDecimal currentTotal = score.getNormalizedScore() != null 
                ? score.getNormalizedScore().multiply(BigDecimal.valueOf(count)) 
                : BigDecimal.ZERO;
        
        BigDecimal newScore = currentTotal.add(assessmentScore).divide(BigDecimal.valueOf(count + 1), 2, RoundingMode.HALF_UP);
        
        score.setNormalizedScore(newScore);
        score.setAssessmentCount(count + 1);
        score.setCompetencyLevel(determineLevel(newScore));
        score.setConfidenceScore(calculateConfidence(score.getAssessmentCount()));
        score.setLastEvaluatedAt(Instant.now());
        score.setIndustryBenchmark(BigDecimal.valueOf(75.0)); // Mock benchmark

        competencyRepository.save(score);
    }

    private void generateAiReport(CandidateProfile candidate, AssessmentResult result) {
        // Trigger async evaluation via AiService
        // and save to AICompetencyReport entity when callback or future completes.
        
        AICompetencyReport report = AICompetencyReport.builder()
                .candidate(candidate)
                .summary("AI Evaluation in progress based on recent " + result.getAssessment().getSkillDomain() + " assessment.")
                .strengths("[]")
                .areasForGrowth("[]")
                .readinessScore(result.getPercentageScore().multiply(BigDecimal.valueOf(0.9))) // Simple proxy
                .modelVersion("hiresignal-intelligence-v1")
                .build();
        
        reportRepository.save(report);
    }

    private CompetencyLevel determineLevel(BigDecimal score) {
        double val = score.doubleValue();
        if (val >= 90) return CompetencyLevel.MASTERY;
        if (val >= 75) return CompetencyLevel.EXPERT;
        if (val >= 60) return CompetencyLevel.PROFICIENT;
        if (val >= 40) return CompetencyLevel.INTERMEDIATE;
        return CompetencyLevel.NOVICE;
    }

    private BigDecimal calculateConfidence(int count) {
        // Confidence grows with more assessments
        double conf = Math.min(100.0, 40.0 + (count * 15.0));
        return BigDecimal.valueOf(conf);
    }
}
