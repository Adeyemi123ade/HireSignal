package com.hiresignal.candidate.repository;

import com.hiresignal.candidate.domain.Skill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link Skill} entities.
 */
@Repository
public interface SkillRepository extends JpaRepository<Skill, UUID> {

    Optional<Skill> findBySlug(String slug);

    boolean existsBySlug(String slug);

    /** Returns active skills in a category, ordered by usage count descending (popularity). */
    @Query("""
            SELECT s FROM Skill s
            WHERE s.category.id = :categoryId
              AND s.active = TRUE
              AND s.deletedAt IS NULL
            ORDER BY s.usageCount DESC, s.name ASC
            """)
    List<Skill> findByCategoryOrderByPopularity(@Param("categoryId") UUID categoryId);

    /** Full-text search on skill name — supports partial match via ILIKE. */
    @Query(value = """
            SELECT * FROM skills
            WHERE deleted_at IS NULL
              AND is_active = TRUE
              AND name ILIKE :query
            ORDER BY usage_count DESC, name ASC
            """, nativeQuery = true)
    Page<Skill> searchByName(@Param("query") String query, Pageable pageable);

    /** Increments usage_count atomically after a skill is selected by a candidate. */
    @Modifying
    @Transactional
    @Query("UPDATE Skill s SET s.usageCount = s.usageCount + 1 WHERE s.id = :id")
    void incrementUsageCount(@Param("id") UUID id);

    /** Decrements usage_count atomically after a skill is removed by a candidate. */
    @Modifying
    @Transactional
    @Query("UPDATE Skill s SET s.usageCount = s.usageCount - 1 WHERE s.id = :id AND s.usageCount > 0")
    void decrementUsageCount(@Param("id") UUID id);

    /** Finds skills by their IDs (for bulk operations). */
    @Query("SELECT s FROM Skill s WHERE s.id IN :ids AND s.active = TRUE AND s.deletedAt IS NULL")
    List<Skill> findAllActiveByIds(@Param("ids") List<UUID> ids);
}
