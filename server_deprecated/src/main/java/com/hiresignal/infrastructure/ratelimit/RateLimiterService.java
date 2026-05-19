package com.hiresignal.infrastructure.ratelimit;

import com.hiresignal.infrastructure.redis.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Redis-backed sliding window rate limiter for HireSignal API endpoints.
 *
 * <p>Uses an atomic Redis counter per key with a TTL window to enforce
 * request rate limits without distributed coordination overhead.
 *
 * <p><b>Usage examples:</b>
 * <ul>
 *   <li>Auth endpoints: 10 requests/minute per IP</li>
 *   <li>Assessment submission: 3 attempts per session</li>
 *   <li>AI report generation: 5 requests/hour per candidate</li>
 * </ul>
 *
 * <p>Rate limit keys follow the pattern:
 * {@code hiresignal:ratelimit:<bucket>:<identifier>}
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimiterService {

    private final RedisService redisService;

    private static final String RATE_LIMIT_KEY_PREFIX = "ratelimit:";

    /**
     * Checks whether the caller is within the allowed rate limit.
     *
     * <p>On first request within a window, the key is created with the given TTL.
     * Subsequent requests increment the counter. When the counter exceeds the limit,
     * the method returns {@code false}.
     *
     * @param bucket      logical bucket name (e.g., "auth:login", "ai:report")
     * @param identifier  unique caller identifier (IP address or user ID)
     * @param maxRequests maximum allowed requests within the window
     * @param window      time window duration for the rate limit
     * @return {@code true} if the request is allowed, {@code false} if rate-limited
     */
    public boolean isAllowed(String bucket, String identifier, int maxRequests, Duration window) {
        String key = buildKey(bucket, identifier);

        try {
            Long count = redisService.increment(key);

            if (count == null) {
                // Redis unavailable — fail open (allow request, log warning)
                log.warn("Rate limiter unavailable for key={}, failing open", key);
                return true;
            }

            if (count == 1L) {
                // First request in this window — set the TTL
                redisService.expire(key, window);
            }

            boolean allowed = count <= maxRequests;
            if (!allowed) {
                log.warn("Rate limit exceeded — bucket={} identifier={} count={} max={}",
                        bucket, identifier, count, maxRequests);
            }
            return allowed;

        } catch (Exception ex) {
            log.error("Rate limiter error for key={}: {}", key, ex.getMessage());
            return true; // Fail open
        }
    }

    /**
     * Returns the remaining allowed requests in the current window.
     *
     * @param bucket      logical bucket name
     * @param identifier  unique caller identifier
     * @param maxRequests maximum allowed requests
     * @return remaining request count (may be negative if exceeded)
     */
    public long getRemainingRequests(String bucket, String identifier, int maxRequests) {
        String key = buildKey(bucket, identifier);
        return redisService.get(key, Long.class)
                .map(count -> Math.max(0L, maxRequests - count))
                .orElse((long) maxRequests);
    }

    /**
     * Resets the rate limit counter for a specific bucket/identifier combination.
     * Use for trusted operations like successful email verification.
     */
    public void reset(String bucket, String identifier) {
        String key = buildKey(bucket, identifier);
        redisService.delete(key);
        log.debug("Rate limit reset — bucket={} identifier={}", bucket, identifier);
    }

    // ── Predefined Rate Limit Buckets ────────────────────────────────────────

    /** Checks the authentication login rate limit (10 req/min per IP). */
    public boolean isAuthLoginAllowed(String clientIp) {
        return isAllowed("auth:login", clientIp, 10, Duration.ofMinutes(1));
    }

    /** Checks the registration rate limit (5 req/15min per IP). */
    public boolean isAuthRegisterAllowed(String clientIp) {
        return isAllowed("auth:register", clientIp, 5, Duration.ofMinutes(15));
    }

    /** Checks the password reset request rate limit (3 req/hour per email). */
    public boolean isPasswordResetAllowed(String email) {
        return isAllowed("auth:password_reset", email, 3, Duration.ofHours(1));
    }

    /** Checks the AI report generation rate limit (5 req/hour per candidate). */
    public boolean isAiReportGenerationAllowed(String candidateId) {
        return isAllowed("ai:report", candidateId, 5, Duration.ofHours(1));
    }

    /** Checks the general API rate limit (60 req/min per user). */
    public boolean isApiRequestAllowed(String userId) {
        return isAllowed("api:general", userId, 60, Duration.ofMinutes(1));
    }

    // ── Private Helpers ──────────────────────────────────────────────────────

    private String buildKey(String bucket, String identifier) {
        return RATE_LIMIT_KEY_PREFIX + bucket + ":" + identifier;
    }
}
