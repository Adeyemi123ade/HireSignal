package com.hiresignal.passport.domain;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.common.entity.BaseEntity;
import com.hiresignal.intelligence.domain.CompetencyLevel;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Verified competency certificate awarded to a candidate.
 */
@Entity
@Table(name = "certificates")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Certificate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidate;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "verification_id", nullable = false, unique = true, length = 50)
    private String verificationId;

    @Column(name = "qr_code_url", columnDefinition = "TEXT")
    private String qrCodeUrl;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "skill_domain", nullable = false, length = 100)
    private String skillDomain;

    @Enumerated(EnumType.STRING)
    @Column(name = "competency_level", nullable = false, length = 20)
    private CompetencyLevel competencyLevel;

    @Column(name = "score_percentage", precision = 5, scale = 2)
    private BigDecimal scorePercentage;

    @Column(name = "pdf_url", columnDefinition = "TEXT")
    private String pdfUrl;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    @Column(name = "is_revoked", nullable = false)
    private boolean revoked;

    @Column(name = "revocation_reason", columnDefinition = "TEXT")
    private String revocationReason;
}
