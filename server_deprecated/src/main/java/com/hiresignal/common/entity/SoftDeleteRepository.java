package com.hiresignal.common.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Base JPA repository interface for all HireSignal domain entities.
 *
 * <p>Extends {@link JpaRepository} with soft-delete aware query methods.
 * All finder methods on concrete repositories should prefer the {@code findActive*}
 * variants to automatically exclude soft-deleted records.
 *
 * <p>Annotated with {@code @NoRepositoryBean} to prevent Spring from creating
 * a bean for this interface directly.
 *
 * @param <T> entity type extending {@link BaseEntity}
 */
@NoRepositoryBean
public interface SoftDeleteRepository<T extends BaseEntity> extends JpaRepository<T, UUID> {

    /**
     * Finds all entities where {@code deletedAt} is null (active records only).
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.deletedAt IS NULL")
    List<T> findAllActive();

    /**
     * Finds an active (non-deleted) entity by its UUID.
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.id = :id AND e.deletedAt IS NULL")
    Optional<T> findActiveById(@Param("id") UUID id);

    /**
     * Counts all non-deleted entities.
     */
    @Query("SELECT COUNT(e) FROM #{#entityName} e WHERE e.deletedAt IS NULL")
    long countActive();

    /**
     * Performs a soft delete by setting {@code deletedAt} to the current timestamp.
     * This is the preferred deletion mechanism — records are never physically removed.
     */
    @Modifying
    @Query("UPDATE #{#entityName} e SET e.deletedAt = :deletedAt WHERE e.id = :id AND e.deletedAt IS NULL")
    int softDeleteById(@Param("id") UUID id, @Param("deletedAt") Instant deletedAt);

    /**
     * Restores a soft-deleted entity by clearing its {@code deletedAt} timestamp.
     */
    @Modifying
    @Query("UPDATE #{#entityName} e SET e.deletedAt = NULL WHERE e.id = :id AND e.deletedAt IS NOT NULL")
    int restoreById(@Param("id") UUID id);

    /**
     * Returns {@code true} if an active entity with the given ID exists.
     */
    @Query("SELECT COUNT(e) > 0 FROM #{#entityName} e WHERE e.id = :id AND e.deletedAt IS NULL")
    boolean existsActiveById(@Param("id") UUID id);
}
