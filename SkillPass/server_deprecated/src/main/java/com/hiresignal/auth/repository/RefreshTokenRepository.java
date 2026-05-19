package com.hiresignal.auth.repository;

import com.hiresignal.auth.domain.RefreshToken;
import com.hiresignal.auth.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link RefreshToken} entities.
 *
 * <p>Refresh tokens are never soft-deleted — they are explicitly revoked or
 * physically cleaned up by the scheduled token purge job.
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    /** Finds a valid (non-revoked, non-expired) refresh token by its value. */
    @Query("""
            SELECT rt FROM RefreshToken rt
            WHERE rt.token = :token
              AND rt.revoked = false
              AND rt.expiresAt > :now
            """)
    Optional<RefreshToken> findValidToken(@Param("token") String token,
                                          @Param("now") Instant now);

    /** Finds a refresh token by its raw value regardless of state. */
    Optional<RefreshToken> findByToken(String token);

    /** Revokes all refresh tokens for a user — used on logout-all-devices. */
    @Modifying
    @Query("""
            UPDATE RefreshToken rt SET rt.revoked = true, rt.revokedAt = :now
            WHERE rt.user.id = :userId AND rt.revoked = false
            """)
    int revokeAllByUserId(@Param("userId") UUID userId, @Param("now") Instant now);

    /** Revokes a single token by its value. */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.revoked = true, rt.revokedAt = :now WHERE rt.token = :token")
    int revokeByToken(@Param("token") String token, @Param("now") Instant now);

    /** Counts active (valid) tokens for a user — useful for detecting token flooding. */
    @Query("""
            SELECT COUNT(rt) FROM RefreshToken rt
            WHERE rt.user.id = :userId
              AND rt.revoked = false
              AND rt.expiresAt > :now
            """)
    long countActiveTokensByUserId(@Param("userId") UUID userId, @Param("now") Instant now);

    /** Deletes all expired and revoked tokens — called by the scheduled cleanup job. */
    @Modifying
    @Query("""
            DELETE FROM RefreshToken rt
            WHERE rt.revoked = true OR rt.expiresAt < :before
            """)
    int deleteExpiredAndRevokedBefore(@Param("before") Instant before);
}
