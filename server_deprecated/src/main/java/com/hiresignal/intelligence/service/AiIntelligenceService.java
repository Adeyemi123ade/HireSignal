package com.hiresignal.intelligence.service;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.candidate.repository.CandidateProfileRepository;
import com.hiresignal.common.exception.HireSignalException;
import com.hiresignal.intelligence.dto.IntelligenceResponse;
import com.hiresignal.intelligence.mapper.IntelligenceMapper;
import com.hiresignal.intelligence.repository.AICompetencyReportRepository;
import com.hiresignal.intelligence.repository.CareerRecommendationRepository;
import com.hiresignal.intelligence.repository.CompetencyScoreRepository;
import com.hiresignal.intelligence.repository.TrustScoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Main intelligence facade service.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiIntelligenceService {

    private final CandidateProfileRepository   candidateRepository;
    private final TrustScoreRepository         trustScoreRepository;
    private final CompetencyScoreRepository     competencyRepository;
    private final AICompetencyReportRepository  reportRepository;
    private final CareerRecommendationRepository careerRepository;

    @Transactional(readOnly = true)
    public IntelligenceResponse.Profile getCandidateIntelligence(UUID userId) {
        CandidateProfile candidate = candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "CANDIDATE_NOT_FOUND", "Candidate profile not found"));

        var trust = trustScoreRepository.findByCandidateIdAndDeletedAtIsNull(candidate.getId())
                .map(IntelligenceMapper::toTrustMetrics)
                .orElse(null);

        var competencies = competencyRepository.findByCandidateId(candidate.getId()).stream()
                .map(IntelligenceMapper::toCompetencyMetric)
                .collect(Collectors.toList());

        var report = reportRepository.findFirstByCandidateIdAndDeletedAtIsNullOrderByCreatedAtDesc(candidate.getId())
                .map(IntelligenceMapper::toAnalysisSummary)
                .orElse(null);

        var recommendations = careerRepository.findByCandidateId(candidate.getId()).stream()
                .map(IntelligenceMapper::toRecommendationView)
                .collect(Collectors.toList());

        return IntelligenceResponse.Profile.builder()
                .candidateId(candidate.getId())
                .trust(trust)
                .competencies(competencies)
                .careerRecommendations(recommendations)
                .topAnalysis(report)
                .build();
    }
}
