package com.hiresignal.candidate.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Hierarchical taxonomy of professional skills.
 *
 * <p>Categories may have a parent for sub-categorisation (e.g.,
 * "Software Engineering" → "Frontend Development").
 *
 * <p><b>Design decisions:</b>
 * <ul>
 *   <li>Self-referencing parent supports unlimited depth (2–3 levels recommended)</li>
 *   <li>{@code slug} is URL-safe and stable for external references</li>
 *   <li>Soft-deleted categories cascade to skills at the DB level</li>
 * </ul>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "skill_categories",
        indexes = {
                @Index(name = "idx_skill_categories_slug",   columnList = "slug",      unique = true),
                @Index(name = "idx_skill_categories_parent", columnList = "parent_id"),
                @Index(name = "idx_skill_categories_active", columnList = "is_active"),
        }
)
public class SkillCategory extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /** URL-safe, human-readable identifier (e.g., {@code software-engineering}). */
    @Column(name = "slug", nullable = false, unique = true, length = 120)
    private String slug;

    @Column(name = "description")
    private String description;

    /** Optional icon/image URL for UI display. */
    @Column(name = "icon_url")
    private String iconUrl;

    /** Optional parent category for hierarchical nesting. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private SkillCategory parent;

    /** Child sub-categories. */
    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<SkillCategory> children = new ArrayList<>();

    /** Skills belonging to this category. */
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<Skill> skills = new ArrayList<>();

    /** Display ordering in the UI. */
    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private int sortOrder = 0;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;
}
