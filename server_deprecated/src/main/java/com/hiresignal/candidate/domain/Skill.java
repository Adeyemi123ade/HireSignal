package com.hiresignal.candidate.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * An individual professional skill within a {@link SkillCategory}.
 *
 * <p>Skills are created by admins (verified) or by candidates suggesting new skills
 * (unverified, pending approval). Usage count is denormalized for performance
 * in skills-search queries.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "skills",
        indexes = {
                @Index(name = "idx_skills_slug",     columnList = "slug",       unique = true),
                @Index(name = "idx_skills_category", columnList = "category_id"),
                @Index(name = "idx_skills_active",   columnList = "is_active"),
        }
)
public class Skill extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private SkillCategory category;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /** URL-safe identifier (e.g., {@code react-js}). */
    @Column(name = "slug", nullable = false, unique = true, length = 120)
    private String slug;

    @Column(name = "description")
    private String description;

    /**
     * Whether this skill has been curated/approved by an admin.
     * Unverified skills are still visible but ranked lower in search results.
     */
    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private boolean verified = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    /**
     * Denormalized count of candidates who have selected this skill.
     * Updated by the skill selection service for fast popularity sorting.
     */
    @Column(name = "usage_count", nullable = false)
    @Builder.Default
    private long usageCount = 0L;

    /** Increments the usage counter when a candidate selects this skill. */
    public void incrementUsage() {
        this.usageCount++;
    }

    /** Decrements the usage counter when a candidate removes this skill. */
    public void decrementUsage() {
        if (this.usageCount > 0) {
            this.usageCount--;
        }
    }
}
