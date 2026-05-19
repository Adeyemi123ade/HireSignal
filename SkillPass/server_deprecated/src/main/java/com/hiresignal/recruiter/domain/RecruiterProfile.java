package com.hiresignal.recruiter.domain;

import com.hiresignal.auth.domain.User;
import com.hiresignal.candidate.domain.VerificationStatus;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Extension of the User entity for recruiters and hiring managers.
 */
@Entity
@Table(name = "recruiter_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "company_name", nullable = false, length = 200)
    private String companyName;

    @Column(name = "company_website", columnDefinition = "TEXT")
    private String companyWebsite;

    @Column(name = "company_logo_url", columnDefinition = "TEXT")
    private String companyLogoUrl;

    @Column(name = "company_description", columnDefinition = "TEXT")
    private String companyDescription;

    @Column(name = "company_size", length = 50)
    private String companySize;

    @Column(length = 100)
    private String industry;

    @Column(name = "job_title", length = 150)
    private String jobTitle;

    @Column(length = 100)
    private String department;

    @Column(name = "is_admin_for_company", nullable = false)
    private boolean adminForCompany;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 20)
    @Builder.Default
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Column(name = "verified_at")
    private Instant verifiedAt;
}
