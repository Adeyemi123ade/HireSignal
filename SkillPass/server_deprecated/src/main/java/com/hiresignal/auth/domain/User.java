package com.hiresignal.auth.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

/**
 * Core User entity — the primary identity record for all HireSignal principals.
 *
 * <p>A single {@code User} record represents the shared authentication identity.
 * Domain-specific profiles (CandidateProfile, RecruiterProfile) are linked via
 * one-to-one relationships in their respective modules.
 *
 * <p><b>Design decisions:</b>
 * <ul>
 *   <li>Extends {@link BaseEntity} for UUID PK, optimistic locking, and full audit</li>
 *   <li>Implements {@link org.springframework.security.core.userdetails.UserDetails}
 *       via {@link UserPrincipal} — the entity stays pure JPA</li>
 *   <li>Email is the canonical login identifier across all auth providers</li>
 *   <li>OAuth users have {@code passwordHash = null} — enforced at service level</li>
 *   <li>Soft delete inherited from {@link BaseEntity}</li>
 * </ul>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "users",
        indexes = {
                @Index(name = "idx_users_email",             columnList = "email",              unique = true),
                @Index(name = "idx_users_email_token",       columnList = "email_token"),
                @Index(name = "idx_users_reset_token",       columnList = "password_reset_token"),
                @Index(name = "idx_users_provider_id",       columnList = "provider, provider_id"),
                @Index(name = "idx_users_account_status",    columnList = "account_status"),
        }
)
public class User extends BaseEntity {

    // ── Identity ─────────────────────────────────────────────────────────────

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "avatar_public_id")
    private String avatarPublicId;

    // ── Auth / Credentials ────────────────────────────────────────────────────

    @Column(name = "password_hash")
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 20)
    @Builder.Default
    private AuthProvider provider = AuthProvider.LOCAL;

    /** External OAuth2 subject identifier (e.g., Google sub, GitHub id). */
    @Column(name = "provider_id")
    private String providerId;

    // ── Account State ─────────────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 30)
    @Builder.Default
    private AccountStatus accountStatus = AccountStatus.PENDING_VERIFICATION;

    @Column(name = "email_verified", nullable = false)
    @Builder.Default
    private boolean emailVerified = false;

    // ── Email Verification ────────────────────────────────────────────────────

    @Column(name = "email_token", length = 100)
    private String emailToken;

    @Column(name = "email_token_expiry")
    private Instant emailTokenExpiry;

    // ── Password Reset ────────────────────────────────────────────────────────

    @Column(name = "password_reset_token", length = 100)
    private String passwordResetToken;

    @Column(name = "password_reset_expiry")
    private Instant passwordResetExpiry;

    // ── Login Tracking ────────────────────────────────────────────────────────

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    @Column(name = "last_login_ip", length = 45)
    private String lastLoginIp;

    @Column(name = "failed_login_attempts", nullable = false)
    @Builder.Default
    private int failedLoginAttempts = 0;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    // ── Lifecycle Helpers ─────────────────────────────────────────────────────

    /** @return Full display name (first + last name). */
    @Transient
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /** @return {@code true} if the account is active and email is verified. */
    @Transient
    public boolean isFullyActive() {
        return accountStatus == AccountStatus.ACTIVE && emailVerified;
    }

    /** @return {@code true} if the account is currently locked. */
    @Transient
    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(Instant.now());
    }

    /** Records a successful login — clears failures, updates timestamp. */
    public void recordSuccessfulLogin(String ipAddress) {
        this.lastLoginAt            = Instant.now();
        this.lastLoginIp            = ipAddress;
        this.failedLoginAttempts    = 0;
        this.lockedUntil            = null;
    }

    /** Records a failed login attempt. Locks the account after 5 failures. */
    public void recordFailedLogin() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 5) {
            this.lockedUntil = Instant.now().plusSeconds(15 * 60); // 15-minute lockout
        }
    }

    /** Activates the account after email verification. */
    public void activate() {
        this.emailVerified  = true;
        this.accountStatus  = AccountStatus.ACTIVE;
        this.emailToken     = null;
        this.emailTokenExpiry = null;
    }

    /** Returns the Spring Security authority list for this user. */
    @Transient
    public Collection<org.springframework.security.core.authority.SimpleGrantedAuthority> getAuthorities() {
        return List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority(role.toSpringRole()));
    }
}
