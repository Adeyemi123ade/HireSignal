package com.hiresignal.candidate.repository;

import com.hiresignal.candidate.domain.SkillCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link SkillCategory} entities.
 */
@Repository
public interface SkillCategoryRepository extends JpaRepository<SkillCategory, UUID> {

    Optional<SkillCategory> findBySlug(String slug);

    boolean existsBySlug(String slug);

    /** Returns all active top-level categories (no parent), sorted by sort_order. */
    @Query("""
            SELECT sc FROM SkillCategory sc
            WHERE sc.parent IS NULL
              AND sc.active = TRUE
              AND sc.deletedAt IS NULL
            ORDER BY sc.sortOrder ASC
            """)
    List<SkillCategory> findAllTopLevelActive();

    /** Returns active top-level categories with their children loaded. */
    @Query("""
            SELECT DISTINCT sc FROM SkillCategory sc
            LEFT JOIN FETCH sc.children child
            WHERE sc.parent IS NULL
              AND sc.active = TRUE
              AND sc.deletedAt IS NULL
            ORDER BY sc.sortOrder ASC
            """)
    List<SkillCategory> findAllTopLevelWithChildren();
}
