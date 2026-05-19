package com.hiresignal.auth.repository;

import com.hiresignal.auth.domain.AccountStatus;
import com.hiresignal.auth.domain.User;
import com.hiresignal.auth.domain.UserRole;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link User} entities.
 *
 * <p>Extends {@link SoftDeleteRepository} for soft-delete aware base operations.
 * Custom queries follow the pattern of excluding soft-deleted records.
 */
@Repository
public interface UserRepository extends SoftDeleteRepository<User> {

    // ── Lookup ────────────────────────────────────────────────────────────────

    /** Finds an active user by email address (case-insensitive). */
    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email) AND u.deletedAt IS NULL")
    Optional<User> findByEmailIgnoreCase(@Param("email") String email);

    /** Finds an active user by their OAuth provider + external subject ID. */
    @Query("SELECT u FROM User u WHERE u.provider = :provider AND u.providerId = :providerId AND u.deletedAt IS NULL")
    Optional<User> findByProviderAndProviderId(@Param("provider") String provider,
                                               @Param("providerId") String providerId);

    /** Finds a user by their email verification token. */
    @Query("SELECT u FROM User u WHERE u.emailToken = :token AND u.deletedAt IS NULL")
    Optional<User> findByEmailToken(@Param("token") String token);

    /** Finds a user by their password reset token. */
    @Query("SELECT u FROM User u WHERE u.passwordResetToken = :token AND u.deletedAt IS NULL")
    Optional<User> findByPasswordResetToken(@Param("token") String token);

    // ── Existence Checks ──────────────────────────────────────────────────────

    /** Returns {@code true} if a non-deleted user with this email exists. */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE LOWER(u.email) = LOWER(:email) AND u.deletedAt IS NULL")
    boolean existsByEmailIgnoreCase(@Param("email") String email);

    // ── State Mutations ───────────────────────────────────────────────────────

    /** Updates the account status for a specific user. */
    @Modifying
    @Query("UPDATE User u SET u.accountStatus = :status, u.updatedAt = :now WHERE u.id = :id")
    int updateAccountStatus(@Param("id") UUID id,
                            @Param("status") AccountStatus status,
                            @Param("now") Instant now);

    /** Clears the password reset token fields. */
    @Modifying
    @Query("UPDATE User u SET u.passwordResetToken = NULL, u.passwordResetExpiry = NULL, u.updatedAt = :now WHERE u.id = :id")
    int clearPasswordResetToken(@Param("id") UUID id, @Param("now") Instant now);

    /** Updates last login metadata. */
    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :loginAt, u.lastLoginIp = :ip, u.failedLoginAttempts = 0, u.lockedUntil = NULL WHERE u.id = :id")
    int updateLastLogin(@Param("id") UUID id,
                        @Param("loginAt") Instant loginAt,
                        @Param("ip") String ip);

    /** Increments failed login attempts. Locks account if >= 5 attempts. */
    @Modifying
    @Query("""
            UPDATE User u SET
                u.failedLoginAttempts = u.failedLoginAttempts + 1,
                u.lockedUntil = CASE WHEN u.failedLoginAttempts + 1 >= 5
                    THEN :lockUntil ELSE u.lockedUntil END
            WHERE u.id = :id
            """)
    int incrementFailedLoginAttempts(@Param("id") UUID id, @Param("lockUntil") Instant lockUntil);

    // ── Admin Queries ─────────────────────────────────────────────────────────

    /** Counts active users by role — for admin dashboard metrics. */
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.deletedAt IS NULL")
    long countByRole(@Param("role") UserRole role);
}
