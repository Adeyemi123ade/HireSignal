package com.hiresignal.common.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * Base entity providing UUID primary key, optimistic locking, and full JPA audit fields.
 *
 * <p>All HireSignal domain entities must extend this class to ensure consistent
 * identity, change tracking, and audit traceability across the platform.
 *
 * <p><b>Contract:</b>
 * <ul>
 *   <li>Primary key is a randomly generated UUID — never auto-incremented integers.</li>
 *   <li>Optimistic locking via {@code @Version} prevents lost updates under concurrency.</li>
 *   <li>Audit fields are populated automatically by Spring Data JPA Auditing.</li>
 *   <li>Soft delete support via {@code deletedAt} — entities are never physically removed.</li>
 * </ul>
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * UUID primary key — generated server-side using the standard random strategy.
     * Using UUID prevents enumeration attacks and simplifies distributed ID generation.
     */
    @Id
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    private UUID id;

    /**
     * Optimistic locking version field — automatically managed by Hibernate.
     * Prevents concurrent overwrites without requiring database-level locks.
     */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    /**
     * Timestamp when this record was first persisted — set once, never updated.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Timestamp of the most recent update to this record.
     */
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Identifier of the principal who created this record.
     * Populated automatically via {@link com.hiresignal.infrastructure.config.AuditorAwareImpl}.
     */
    @CreatedBy
    @Column(name = "created_by", updatable = false, length = 100)
    private String createdBy;

    /**
     * Identifier of the principal who last modified this record.
     */
    @LastModifiedBy
    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    /**
     * Soft-delete timestamp. {@code null} means the record is active.
     * When set, the record is considered logically deleted.
     */
    @Column(name = "deleted_at")
    private Instant deletedAt;

    // ── Lifecycle Helpers ────────────────────────────────────────────────────

    /**
     * @return {@code true} if this entity has been soft-deleted.
     */
    @Transient
    public boolean isDeleted() {
        return deletedAt != null;
    }

    /**
     * Marks this entity as soft-deleted by setting the deletion timestamp.
     */
    public void softDelete() {
        this.deletedAt = Instant.now();
    }

    /**
     * Restores a previously soft-deleted entity.
     */
    public void restore() {
        this.deletedAt = null;
    }

    // ── Equality ────────────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseEntity other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : getClass().hashCode();
    }

    @Override
    public String toString() {
        return "%s{id=%s}".formatted(getClass().getSimpleName(), id);
    }
}
