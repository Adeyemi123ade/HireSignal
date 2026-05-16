package com.hiresignal.admin.domain;

import com.hiresignal.auth.domain.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/**
 * Automated red flags detected across the platform.
 */
@Entity
@Table(name = "fraud_signals")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudSignal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "session_id")
    private UUID sessionId;

    @Column(name = "signal_type", nullable = false, length = 100)
    private String signalType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private FraudSeverity severity = FraudSeverity.MEDIUM;

    @JdbcTypeCode(SqlTypes.JSON)
    private String evidence;

    @Column(name = "is_resolved", nullable = false)
    private boolean resolved;

    @Column(name = "resolution_notes", columnDefinition = "TEXT")
    private String resolutionNotes;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
