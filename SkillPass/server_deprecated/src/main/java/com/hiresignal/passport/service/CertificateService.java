package com.hiresignal.passport.service;

import com.hiresignal.common.exception.HireSignalException;
import com.hiresignal.intelligence.domain.CompetencyLevel;
import com.hiresignal.passport.domain.Certificate;
import com.hiresignal.passport.dto.PassportResponse;
import com.hiresignal.passport.mapper.PassportMapper;
import com.hiresignal.passport.repository.CertificateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Service for awarding and verifying certificates.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private static final String ALPHA_NUMERIC = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();

    @Transactional(readOnly = true)
    public PassportResponse.CertificateView verifyCertificate(String verificationId) {
        return certificateRepository.findByVerificationIdAndDeletedAtIsNull(verificationId)
                .map(PassportMapper::toCertificateView)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "CERTIFICATE_NOT_FOUND", "Certificate not found or invalid"));
    }

    @Transactional
    public void awardCertificate(com.hiresignal.candidate.domain.CandidateProfile candidate, String domain, CompetencyLevel level) {
        String vId = generateVerificationId();
        
        Certificate certificate = Certificate.builder()
                .candidate(candidate)
                .title("Certified " + domain + " - " + level.name())
                .verificationId(vId)
                .issueDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusYears(2))
                .skillDomain(domain)
                .competencyLevel(level)
                .qrCodeUrl("https://hiresignal.com/verify/" + vId)
                .build();
        
        certificateRepository.save(certificate);
        log.info("Awarded certificate {} to candidate {}", vId, candidate.getId());
    }

    private String generateVerificationId() {
        StringBuilder sb = new StringBuilder("HS-");
        sb.append(LocalDate.now().getYear()).append("-");
        for (int i = 0; i < 8; i++) {
            if (i == 4) sb.append("-");
            sb.append(ALPHA_NUMERIC.charAt(random.nextInt(ALPHA_NUMERIC.length())));
        }
        return sb.toString();
    }
}
