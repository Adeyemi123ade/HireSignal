package com.hiresignal.passport.domain;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Configuration for a candidate's shareable public talent passport.
 */
@Entity
@Table(name = "public_talent_passports")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicTalentPassport extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidate;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PassportVisibility visibility = PassportVisibility.PRIVATE;

    @Column(name = "show_competencies", nullable = false)
    @Builder.Default
    private boolean showCompetencies = true;

    @Column(name = "show_trust_score", nullable = false)
    @Builder.Default
    private boolean showTrustScore = true;

    @Column(name = "show_certificates", nullable = false)
    @Builder.Default
    private boolean showCertificates = true;

    @Column(name = "show_portfolio", nullable = false)
    @Builder.Default
    private boolean showPortfolio = true;

    @Column(name = "show_experience", nullable = false)
    @Builder.Default
    private boolean showExperience = true;

    @Column(name = "show_contact_info", nullable = false)
    @Builder.Default
    private boolean showContactInfo = false;

    @Column(name = "view_count", nullable = false)
    private int viewCount;

    @Column(name = "last_viewed_at")
    private Instant lastViewedAt;

    public void incrementViews() {
        this.viewCount++;
        this.lastViewedAt = Instant.now();
    }
}
