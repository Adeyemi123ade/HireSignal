package com.hiresignal.passport.mapper;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.intelligence.dto.IntelligenceResponse;
import com.hiresignal.passport.domain.Certificate;
import com.hiresignal.passport.domain.PublicTalentPassport;
import com.hiresignal.passport.dto.PassportResponse;
import lombok.experimental.UtilityClass;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for passport and certificate entities.
 */
@UtilityClass
public class PassportMapper {

    public static PassportResponse.PublicView toPublicView(
            PublicTalentPassport passport,
            IntelligenceResponse.TrustMetrics trust,
            List<IntelligenceResponse.CompetencyMetric> competencies,
            List<Certificate> certificates) {

        CandidateProfile candidate = passport.getCandidate();

        return PassportResponse.PublicView.builder()
                .slug(passport.getSlug())
                .candidate(PassportResponse.CandidateInfo.builder()
                        .fullName(candidate.getUser().getFullName())
                        .headline(candidate.getHeadline())
                        .bio(candidate.getBio())
                        .country(candidate.getCountry())
                        .avatarUrl(candidate.getUser().getAvatarUrl())
                        .githubUrl(candidate.getGithubUrl())
                        .linkedinUrl(candidate.getLinkedinUrl())
                        .portfolioUrl(candidate.getPortfolioUrl())
                        .build())
                .trust(passport.isShowTrustScore() ? trust : null)
                .competencies(passport.isShowCompetencies() ? competencies : Collections.emptyList())
                .certificates(passport.isShowCertificates() ? toCertificateViews(certificates) : Collections.emptyList())
                .portfolio(passport.isShowPortfolio() ? toPortfolioViews(candidate) : Collections.emptyList())
                .lastUpdated(passport.getUpdatedAt())
                .build();
    }

    public static List<PassportResponse.CertificateView> toCertificateViews(List<Certificate> certificates) {
        if (certificates == null) return Collections.emptyList();
        return certificates.stream().map(PassportMapper::toCertificateView).collect(Collectors.toList());
    }

    public static PassportResponse.CertificateView toCertificateView(Certificate c) {
        return PassportResponse.CertificateView.builder()
                .id(c.getId())
                .title(c.getTitle())
                .verificationId(c.getVerificationId())
                .skillDomain(c.getSkillDomain())
                .competencyLevel(c.getCompetencyLevel().name())
                .issueDate(c.getIssueDate())
                .expiryDate(c.getExpiryDate())
                .pdfUrl(c.getPdfUrl())
                .imageUrl(c.getImageUrl())
                .qrCodeUrl(c.getQrCodeUrl())
                .build();
    }

    public static List<PassportResponse.PortfolioView> toPortfolioViews(CandidateProfile candidate) {
        if (candidate.getPortfolioLinks() == null) return Collections.emptyList();
        return candidate.getPortfolioLinks().stream().map(p -> 
                PassportResponse.PortfolioView.builder()
                        .title(p.getTitle())
                        .url(p.getUrl())
                        .description(p.getDescription())
                        .linkType(p.getLinkType().name())
                        .build()
        ).collect(Collectors.toList());
    }

    public static PassportResponse.Settings toSettings(PublicTalentPassport passport) {
        return PassportResponse.Settings.builder()
                .slug(passport.getSlug())
                .visibility(passport.getVisibility())
                .showCompetencies(passport.isShowCompetencies())
                .showTrustScore(passport.isShowTrustScore())
                .showCertificates(passport.isShowCertificates())
                .showPortfolio(passport.isShowPortfolio())
                .showExperience(passport.isShowExperience())
                .showContactInfo(passport.isShowContactInfo())
                .viewCount(passport.getViewCount())
                .build();
    }
}
