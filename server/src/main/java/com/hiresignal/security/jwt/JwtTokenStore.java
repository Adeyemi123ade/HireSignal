package com.hiresignal.security.jwt;

import com.hiresignal.infrastructure.redis.RedisService;
import com.hiresignal.security.config.HireSignalSecurityProperties;
import io.jsonwebtoken.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * JWT token store responsible for JWT-to-Redis blacklist coordination.
 *
 * <p>Complements {@link JwtService} by handling token revocation on logout.
 * Stores revoked token JTIs in Redis with their remaining TTL so the blacklist
 * automatically self-cleans without requiring a scheduled job.
 *
 * <p>Also provides the enhanced token generation that embeds role claims,
 * enabling role-based authorization without a DB lookup on every request.
 */
@Slf4j
@Service
public class JwtTokenStore {

    private final JwtService jwtService;
    private final RedisService redisService;
    private final HireSignalSecurityProperties properties;

    public JwtTokenStore(JwtService jwtService, RedisService redisService,
                         HireSignalSecurityProperties properties) {
        this.jwtService    = jwtService;
        this.redisService  = redisService;
        this.properties    = properties;
    }

    // ── Token Generation with Claims ──────────────────────────────────────────

    /**
     * Generates an access token embedding role and userId claims.
     *
     * <p>Embedding roles in the token avoids a DB lookup on every protected request.
     *
     * @param userDetails authenticated principal
     * @param userId      the principal's UUID as a string
     * @param authorities the principal's granted authorities
     * @return signed access token
     */
    public String generateAccessTokenWithClaims(UserDetails userDetails, String userId,
                                                  Collection<? extends GrantedAuthority> authorities) {
        String roles = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId",    userId);
        claims.put("role",      roles);
        claims.put("tokenType", "ACCESS");

        return jwtService.generateAccessToken(claims, userDetails);
    }

    /**
     * Generates a refresh token embedding tokenType claim.
     */
    public String generateRefreshTokenWithClaims(UserDetails userDetails, String userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId",    userId);
        claims.put("tokenType", "REFRESH");
        return jwtService.generateAccessToken(claims, userDetails);
    }

    // ── Token Revocation ──────────────────────────────────────────────────────

    /**
     * Revokes an access token by adding its JTI to the Redis blacklist.
     *
     * <p>The blacklist entry TTL matches the token's remaining validity so
     * the entry is automatically removed after the token would have expired anyway.
     *
     * @param token the JWT access token to revoke
     */
    public void revokeToken(String token) {
        try {
            String jti = jwtService.extractJti(token);
            Date   exp = jwtService.extractExpiration(token);

            long remainingSeconds = (exp.getTime() - System.currentTimeMillis()) / 1000;
            if (remainingSeconds > 0) {
                redisService.blacklistToken(jti, Duration.ofSeconds(remainingSeconds));
                log.info("Token revoked — jti={} remainingTtl={}s", jti, remainingSeconds);
            }
        } catch (JwtException ex) {
            // Already expired or invalid — nothing to revoke
            log.debug("Token revocation skipped — token already invalid: {}", ex.getMessage());
        }
    }

    /**
     * Checks whether a token has been explicitly revoked (blacklisted).
     *
     * @param token the JWT to check
     * @return {@code true} if the token's JTI is in the blacklist
     */
    public boolean isRevoked(String token) {
        try {
            String jti = jwtService.extractJti(token);
            return redisService.isTokenBlacklisted(jti);
        } catch (JwtException ex) {
            return true; // Invalid token treated as revoked
        }
    }

    /**
     * Fully validates a token: signature, expiry, AND blacklist check.
     *
     * <p>Use this in the authentication filter instead of {@link JwtService#isTokenValid}
     * when logout support is required.
     */
    public boolean isTokenFullyValid(String token, UserDetails userDetails) {
        return jwtService.isTokenValid(token, userDetails) && !isRevoked(token);
    }

    // ── Claims Extraction ─────────────────────────────────────────────────────

    /**
     * Extracts the embedded userId claim from a token.
     */
    public String extractUserId(String token) {
        return (String) jwtService.extractClaim(token, claims -> claims.get("userId"));
    }

    /**
     * Extracts the embedded role claim from a token.
     */
    public String extractRole(String token) {
        return (String) jwtService.extractClaim(token, claims -> claims.get("role"));
    }

    /**
     * Extracts the tokenType claim ("ACCESS" or "REFRESH").
     */
    public String extractTokenType(String token) {
        return (String) jwtService.extractClaim(token, claims -> claims.get("tokenType"));
    }

    /**
     * Returns {@code true} if the token is a REFRESH token.
     */
    public boolean isRefreshToken(String token) {
        return "REFRESH".equals(extractTokenType(token));
    }

    /**
     * Returns {@code true} if the token is an ACCESS token.
     */
    public boolean isAccessToken(String token) {
        return "ACCESS".equals(extractTokenType(token));
    }

    /**
     * Returns the remaining validity duration of a token.
     */
    public Duration getRemainingValidity(String token) {
        try {
            Date exp = jwtService.extractExpiration(token);
            long remaining = exp.getTime() - System.currentTimeMillis();
            return remaining > 0 ? Duration.ofMillis(remaining) : Duration.ZERO;
        } catch (JwtException ex) {
            return Duration.ZERO;
        }
    }
}
