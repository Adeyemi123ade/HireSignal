package com.hiresignal.assessment.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/**
 * Logs a single integrity violation event.
 */
@Entity
@Table(name = "session_integrity_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionIntegrityEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private AssessmentSession session;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private IntegrityEventType eventType;

    @Column(nullable = false, length = 10)
    @Builder.Default
    private String severity = "LOW"; // LOW, MEDIUM, HIGH

    @Column(name = "occurred_at", nullable = false)
    @Builder.Default
    private Instant occurredAt = Instant.now();

    @Column(name = "question_index")
    private Integer questionIndex;

    @JdbcTypeCode(SqlTypes.JSON)
    private String metadata;
}
