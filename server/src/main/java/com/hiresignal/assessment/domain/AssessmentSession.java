package com.hiresignal.assessment.domain;

import com.hiresignal.candidate.domain.CandidateProfile;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Tracks a live assessment session for a candidate.
 */
@Entity
@Table(name = "assessment_sessions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentSession extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invitation_id")
    private AssessmentInvitation invitation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SessionStatus status = SessionStatus.INVITED;

    @Column(name = "attempt_number", nullable = false)
    @Builder.Default
    private int attemptNumber = 1;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "question_order")
    private String questionOrder; // JSON array of UUIDs

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "last_active_at")
    private Instant lastActiveAt;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "integrity_violations", nullable = false)
    private int integrityViolations;

    @Column(name = "flagged_for_review", nullable = false)
    private boolean flaggedForReview;

    @Column(name = "webcam_enabled", nullable = false)
    private boolean webcamEnabled;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "browser_fingerprint")
    private String browserFingerprint;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "last_saved_question_index", nullable = false)
    private int lastSavedQuestionIndex;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CandidateResponse> responses = new ArrayList<>();

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SessionIntegrityEvent> integrityEvents = new ArrayList<>();

    public boolean isTimedOut() {
        return expiresAt != null && Instant.now().isAfter(expiresAt) && status.isActive();
    }
}
