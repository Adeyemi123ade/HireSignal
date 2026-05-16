package com.hiresignal.auth.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Persistent refresh token entity enabling secure token rotation.
 *
 * <p>Each refresh token is:
 * <ul>
 *   <li>Stored as a secure random 256-bit value (hashed via SHA-256 in production-grade impl)</li>
 *   <li>One-time use — rotated on every refresh request</li>
 *   <li>Associated with a single {@link User}</li>
 *   <li>Soft-deleted (not physically removed) for audit trail</li>
 * </ul>
 *
 * <p><b>Token rotation strategy:</b> On every {@code /auth/refresh} call,
 * the old refresh token is revoked and a new one is issued. This limits
 * the window of token theft to a single use.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "refresh_tokens",
        indexes = {
                @Index(name = "idx_refresh_tokens_token",   columnList = "token",   unique = true),
                @Index(name = "idx_refresh_tokens_user_id", columnList = "user_id"),
                @Index(name = "idx_refresh_tokens_revoked", columnList = "revoked"),
        }
)
public class RefreshToken extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    /** The raw token value — a cryptographically secure random string. */
    @Column(name = "token", nullable = false, unique = true, length = 512)
    private String token;

    /** Absolute expiry timestamp — tokens are rejected after this. */
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    /** Whether this token has been explicitly revoked (used or logged out). */
    @Column(name = "revoked", nullable = false)
    @Builder.Default
    private boolean revoked = false;

    /** Timestamp when the token was revoked. */
    @Column(name = "revoked_at")
    private Instant revokedAt;

    /** Client IP at time of issuance — for audit and anomaly detection. */
    @Column(name = "issued_ip", length = 45)
    private String issuedIp;

    /** User-agent string at time of issuance. */
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    // ── Lifecycle Helpers ─────────────────────────────────────────────────────

    /** @return {@code true} if this token is expired. */
    @Transient
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    /** @return {@code true} if this token is valid (not revoked and not expired). */
    @Transient
    public boolean isValid() {
        return !revoked && !isExpired();
    }

    /** Revokes this token, recording the revocation timestamp. */
    public void revoke() {
        this.revoked    = true;
        this.revokedAt  = Instant.now();
    }
}
