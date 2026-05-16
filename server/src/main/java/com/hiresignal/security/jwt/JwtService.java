package com.hiresignal.security.jwt;

import com.hiresignal.security.config.HireSignalSecurityProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

/**
 * JWT utility service responsible for token generation, parsing, and validation.
 *
 * <p>Uses HS512 HMAC signing. Both access and refresh tokens are supported.
 * All tokens carry a {@code jti} (JWT ID) claim for revocation via Redis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    private final HireSignalSecurityProperties properties;

    // ── Token Generation ─────────────────────────────────────────────────────

    /**
     * Generates a short-lived access token for the authenticated principal.
     */
    public String generateAccessToken(UserDetails userDetails) {
        return generateAccessToken(new HashMap<>(), userDetails);
    }

    /**
     * Generates an access token with additional custom claims.
     */
    public String generateAccessToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, properties.getJwt().getAccessTokenExpiryMs());
    }

    /**
     * Generates a long-lived refresh token for token rotation.
     */
    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails, properties.getJwt().getRefreshTokenExpiryMs());
    }

    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expiryMs) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())
                .issuer(properties.getJwt().getIssuer())
                .issuedAt(new Date(now))
                .expiration(new Date(now + expiryMs))
                .id(UUID.randomUUID().toString())   // jti for revocation support
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    // ── Token Validation ─────────────────────────────────────────────────────

    /**
     * Validates the token against the UserDetails principal.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    /**
     * Checks if the token has expired.
     */
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // ── Claims Extraction ────────────────────────────────────────────────────

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractJti(String token) {
        return extractClaim(token, Claims::getId);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Validates token signature and structure without checking expiry.
     * Used for refresh token validation flows.
     */
    public boolean isTokenStructurallyValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Token structural validation failed: {}", e.getMessage());
            return false;
        }
    }

    // ── Key Management ───────────────────────────────────────────────────────

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(
                java.util.Base64.getEncoder().encodeToString(
                        properties.getJwt().getSecret().getBytes()
                )
        );
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
