package com.hiresignal.admin.domain;

import com.hiresignal.auth.domain.User;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Administrative case for review and moderation.
 */
@Entity
@Table(name = "moderation_cases")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModerationCase extends BaseEntity {

    @Column(name = "target_id", nullable = false)
    private UUID targetId;

    @Column(name = "target_type", nullable = false, length = 50)
    private String targetType; // USER, ASSESSMENT, etc.

    @Column(name = "case_type", nullable = false, length = 50)
    private String caseType; // SUSPENSION, VERIFICATION, FRAUD

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ModerationStatus status = ModerationStatus.OPEN;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String priority = "MEDIUM";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_admin_id")
    private User assignedAdmin;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
