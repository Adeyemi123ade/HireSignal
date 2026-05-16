package com.hiresignal.recruiter.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Record of a formal job offer sent to a candidate.
 */
@Entity
@Table(name = "job_offers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobOffer extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private JobApplication application;

    @Column(name = "base_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal baseSalary;

    @Column(length = 10)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "equity_info", columnDefinition = "TEXT")
    private String equityInfo;

    @Column(name = "joining_date")
    private LocalDate joiningDate;

    @Column(name = "expiration_date")
    private Instant expirationDate;

    @Column(name = "offer_letter_url", columnDefinition = "TEXT")
    private String offerLetterUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OfferStatus status = OfferStatus.DRAFT;
}
