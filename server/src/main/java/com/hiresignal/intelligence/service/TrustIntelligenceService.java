package com.hiresignal.intelligence.service;

import com.hiresignal.assessment.domain.SessionStatus;
import com.hiresignal.assessment.repository.AssessmentSessionRepository;
import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.candidate.domain.VerificationStatus;
import com.hiresignal.candidate.repository.IdentityVerificationRepository;
import com.hiresignal.intelligence.domain.ReputationMetrics;
import com.hiresignal.intelligence.domain.TrustLevel;
import com.hiresignal.intelligence.domain.TrustScore;
import com.hiresignal.intelligence.repository.ReputationMetricsRepository;
import com.hiresignal.intelligence.repository.TrustScoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for computing and managing composite trust intelligence.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrustIntelligenceService {

    private final TrustScoreRepository         trustScoreRepository;
    private final ReputationMetricsRepository  reputationRepository;
    private final IdentityVerificationRepository identityRepository;
    private final AssessmentSessionRepository  sessionRepository;

    @Transactional
    public TrustScore computeTrustScore(CandidateProfile candidate) {
        log.info("Computing composite trust score for candidate: {}", candidate.getId());

        // 1. Identity Signal (30% weight)
        BigDecimal identitySignal = computeIdentitySignal(candidate);

        // 2. Assessment Integrity Signal (40% weight)
        BigDecimal assessmentSignal = computeAssessmentSignal(candidate);

        // 3. Reputation Signal (20% weight)
        BigDecimal reputationSignal = computeReputationSignal(candidate);

        // 4. Consistency Signal (10% weight)
        BigDecimal consistencySignal = computeConsistencySignal(candidate);

        // Composite Calculation
        BigDecimal composite = identitySignal.multiply(BigDecimal.valueOf(0.3))
                .add(assessmentSignal.multiply(BigDecimal.valueOf(0.4)))
                .add(reputationSignal.multiply(BigDecimal.valueOf(0.2)))
                .add(consistencySignal.multiply(BigDecimal.valueOf(0.1)));

        TrustLevel level = determineTrustLevel(composite, identitySignal);

        TrustScore score = trustScoreRepository.findByCandidateIdAndDeletedAtIsNull(candidate.getId())
                .orElse(TrustScore.builder().candidate(candidate).build());

        score.setCompositeScore(composite.setScale(2, RoundingMode.HALF_UP));
        score.setTrustLevel(level);
        score.setIdentitySignal(identitySignal);
        score.setAssessmentSignal(assessmentSignal);
        score.setReputationSignal(reputationSignal);
        score.setConsistencySignal(consistencySignal);
        score.setLastComputedAt(Instant.now());
        
        // Red Flags Detection logic...
        score.setFlaggedSignals("[]");

        return trustScoreRepository.save(score);
    }

    private BigDecimal computeIdentitySignal(CandidateProfile candidate) {
        return identityRepository.findActiveByCandidateId(candidate.getId())
                .map(v -> v.getStatus() == VerificationStatus.VERIFIED ? BigDecimal.valueOf(100) : BigDecimal.valueOf(50))
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal computeAssessmentSignal(CandidateProfile candidate) {
        var sessions = sessionRepository.findByCandidateId(candidate.getId());
        if (sessions.isEmpty()) return BigDecimal.ZERO;

        long total = sessions.size();
        long flagged = sessions.stream().filter(s -> s.isFlaggedForReview()).count();
        
        double integrityRatio = (double) (total - flagged) / total;
        return BigDecimal.valueOf(integrityRatio * 100).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal computeReputationSignal(CandidateProfile candidate) {
        return reputationRepository.findByCandidateIdAndDeletedAtIsNull(candidate.getId())
                .map(r -> r.getCommunityScore())
                .orElse(BigDecimal.valueOf(50)); // Default mid-reputation
    }

    private BigDecimal computeConsistencySignal(CandidateProfile candidate) {
        // Logic to check score variance over time
        return BigDecimal.valueOf(100); 
    }

    private TrustLevel determineTrustLevel(BigDecimal composite, BigDecimal identity) {
        double score = composite.doubleValue();
        if (identity.doubleValue() < 100) {
            return score > 40 ? TrustLevel.BASIC : TrustLevel.NONE;
        }
        if (score >= 90) return TrustLevel.ELITE;
        if (score >= 70) return TrustLevel.TRUSTED;
        return TrustLevel.VERIFIED;
    }
}
