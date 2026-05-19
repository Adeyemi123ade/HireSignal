package com.hiresignal.recruiter.service;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.candidate.repository.CandidateProfileRepository;
import com.hiresignal.intelligence.domain.CompetencyScore;
import com.hiresignal.intelligence.domain.TrustScore;
import com.hiresignal.intelligence.repository.CompetencyScoreRepository;
import com.hiresignal.intelligence.repository.TrustScoreRepository;
import com.hiresignal.recruiter.dto.TalentSearchRequest;
import com.hiresignal.recruiter.dto.TalentSummaryResponse;
import com.hiresignal.recruiter.repository.SavedCandidateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for the recruiter talent explorer and filtering engine.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TalentDiscoveryService {

    private final CandidateProfileRepository candidateRepository;
    private final TrustScoreRepository       trustScoreRepository;
    private final CompetencyScoreRepository   competencyRepository;
    private final SavedCandidateRepository    savedCandidateRepository;

    @Transactional(readOnly = true)
    public Page<TalentSummaryResponse> searchTalent(UUID recruiterId, TalentSearchRequest request) {
        log.info("Recruiter {} searching talent with criteria: {}", recruiterId, request);

        // In a real implementation, this would use a Specification or QueryDSL 
        // to filter across CandidateProfile, TrustScore, and CompetencyScore.
        // For MVP, we'll implement the structured response mapping.
        
        var pageable = PageRequest.of(request.getPage(), request.getSize());
        var candidatesPage = candidateRepository.findAll(pageable); // Placeholder for filtered query

        List<TalentSummaryResponse> summaries = candidatesPage.getContent().stream()
                .map(c -> mapToSummary(c, recruiterId))
                .collect(Collectors.toList());

        return new PageImpl<>(summaries, pageable, candidatesPage.getTotalElements());
    }

    private TalentSummaryResponse mapToSummary(CandidateProfile candidate, UUID recruiterId) {
        TrustScore trust = trustScoreRepository.findByCandidateIdAndDeletedAtIsNull(candidate.getId()).orElse(null);
        List<CompetencyScore> competencies = competencyRepository.findByCandidateId(candidate.getId());

        return TalentSummaryResponse.builder()
                .candidateId(candidate.getId())
                .fullName(candidate.getUser().getFullName())
                .headline(candidate.getHeadline())
                .avatarUrl(candidate.getUser().getAvatarUrl())
                .country(candidate.getCountry())
                .trustLevel(trust != null ? trust.getTrustLevel() : null)
                .trustScore(trust != null ? trust.getCompositeScore() : null)
                .topCompetencies(competencies.stream()
                        .map(CompetencyScore::getSkillDomain)
                        .limit(3)
                        .collect(Collectors.toList()))
                .identityVerified(candidate.isIdentityVerified())
                .savedByRecruiter(savedCandidateRepository.existsByRecruiterIdAndCandidateId(recruiterId, candidate.getId()))
                .build();
    }
}
