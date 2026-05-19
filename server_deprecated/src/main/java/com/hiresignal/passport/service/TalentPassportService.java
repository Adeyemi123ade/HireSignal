package com.hiresignal.passport.service;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.candidate.repository.CandidateProfileRepository;
import com.hiresignal.common.exception.HireSignalException;
import com.hiresignal.intelligence.dto.IntelligenceResponse;
import com.hiresignal.intelligence.mapper.IntelligenceMapper;
import com.hiresignal.intelligence.repository.CompetencyScoreRepository;
import com.hiresignal.intelligence.repository.TrustScoreRepository;
import com.hiresignal.passport.domain.PassportVisibility;
import com.hiresignal.passport.domain.PublicTalentPassport;
import com.hiresignal.passport.dto.PassportResponse;
import com.hiresignal.passport.dto.PassportUpdateRequest;
import com.hiresignal.passport.mapper.PassportMapper;
import com.hiresignal.passport.repository.CertificateRepository;
import com.hiresignal.passport.repository.PublicTalentPassportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing the public talent passport.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TalentPassportService {

    private final PublicTalentPassportRepository passportRepository;
    private final CandidateProfileRepository     candidateRepository;
    private final TrustScoreRepository           trustScoreRepository;
    private final CompetencyScoreRepository       competencyRepository;
    private final CertificateRepository           certificateRepository;

    @Cacheable(value = "passports", key = "#slug", unless = "#result == null")
    @Transactional(readOnly = true)
    public PassportResponse.PublicView getPublicPassport(String slug) {
        PublicTalentPassport passport = passportRepository.findBySlugAndDeletedAtIsNull(slug)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "PASSPORT_NOT_FOUND", "Talent passport not found"));

        if (passport.getVisibility() == PassportVisibility.PRIVATE) {
            throw new HireSignalException(HttpStatus.FORBIDDEN, "PASSPORT_PRIVATE", "This talent passport is private");
        }

        // Increment views (async or transactional)
        passport.incrementViews();
        passportRepository.save(passport);

        CandidateProfile candidate = passport.getCandidate();
        
        var trust = trustScoreRepository.findByCandidateIdAndDeletedAtIsNull(candidate.getId())
                .map(IntelligenceMapper::toTrustMetrics)
                .orElse(null);

        var competencies = competencyRepository.findByCandidateId(candidate.getId()).stream()
                .map(IntelligenceMapper::toCompetencyMetric)
                .collect(Collectors.toList());

        var certificates = certificateRepository.findActiveByCandidateId(candidate.getId());

        return PassportMapper.toPublicView(passport, trust, competencies, certificates);
    }

    @Transactional(readOnly = true)
    public PassportResponse.Settings getSettings(UUID userId) {
        CandidateProfile candidate = getCandidate(userId);
        PublicTalentPassport passport = getOrCreatePassport(candidate);
        return PassportMapper.toSettings(passport);
    }

    @Transactional
    public PassportResponse.Settings updateSettings(UUID userId, PassportUpdateRequest request) {
        CandidateProfile candidate = getCandidate(userId);
        PublicTalentPassport passport = getOrCreatePassport(candidate);

        if (request.getSlug() != null) {
            passport.setSlug(request.getSlug().toLowerCase());
        }
        if (request.getVisibility() != null) {
            passport.setVisibility(request.getVisibility());
        }
        if (request.getShowCompetencies() != null) {
            passport.setShowCompetencies(request.getShowCompetencies());
        }
        if (request.getShowTrustScore() != null) {
            passport.setShowTrustScore(request.getShowTrustScore());
        }
        if (request.getShowCertificates() != null) {
            passport.setShowCertificates(request.getShowCertificates());
        }
        if (request.getShowPortfolio() != null) {
            passport.setShowPortfolio(request.getShowPortfolio());
        }
        if (request.getShowExperience() != null) {
            passport.setShowExperience(request.getShowExperience());
        }
        if (request.getShowContactInfo() != null) {
            passport.setShowContactInfo(request.getShowContactInfo());
        }

        return PassportMapper.toSettings(passportRepository.save(passport));
    }

    private CandidateProfile getCandidate(UUID userId) {
        return candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "CANDIDATE_NOT_FOUND", "Candidate profile not found"));
    }

    private PublicTalentPassport getOrCreatePassport(CandidateProfile candidate) {
        return passportRepository.findByCandidateIdAndDeletedAtIsNull(candidate.getId())
                .orElseGet(() -> {
                    String initialSlug = candidate.getUser().getFullName().toLowerCase().replace(" ", "-") + "-" + UUID.randomUUID().toString().substring(0, 6);
                    return passportRepository.save(PublicTalentPassport.builder()
                            .candidate(candidate)
                            .slug(initialSlug)
                            .visibility(PassportVisibility.PRIVATE)
                            .build());
                });
    }
}
