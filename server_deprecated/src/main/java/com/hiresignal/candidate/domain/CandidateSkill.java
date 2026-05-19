package com.hiresignal.candidate.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * Junction entity linking a {@link CandidateProfile} to a {@link Skill},
 * with proficiency level and usage metadata.
 *
 * <p>Enforced uniqueness at the DB level: one skill per candidate.
 * Duplicate attempts are rejected by the service before reaching the DB.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "candidate_skills",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_candidate_skill",
                columnNames = {"candidate_id", "skill_id"}
        ),
        indexes = {
                @Index(name = "idx_candidate_skills_candidate", columnList = "candidate_id"),
                @Index(name = "idx_candidate_skills_skill",     columnList = "skill_id"),
                @Index(name = "idx_candidate_skills_primary",   columnList = "candidate_id, is_primary"),
        }
)
public class CandidateSkill extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidateProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(name = "level", nullable = false, length = 20)
    @Builder.Default
    private SkillLevel level = SkillLevel.INTERMEDIATE;

    /** Number of years the candidate has used this skill. {@code null} = unspecified. */
    @Column(name = "years_used")
    private Integer yearsUsed;

    /** Whether this is a primary/featured skill on the candidate's public card. */
    @Column(name = "is_primary", nullable = false)
    @Builder.Default
    private boolean primary = false;
}
