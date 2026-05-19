package com.hiresignal.infrastructure.redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;

/**
 * Centralized Redis service for all direct cache operations across the HireSignal platform.
 *
 * <p>Provides type-safe get/set/delete operations with logging and silent failure handling.
 * Use this service for programmatic cache operations (not annotation-based caching).
 *
 * <p>Key naming convention: {@code hiresignal:<domain>:<identifier>}
 * e.g., {@code hiresignal:session:token:<jti>}
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {

    private static final String KEY_PREFIX = "hiresignal";

    private final RedisTemplate<String, Object> redisTemplate;

    // ── Core Operations ──────────────────────────────────────────────────────

    /**
     * Stores a value with a TTL.
     */
    public void set(String key, Object value, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(buildKey(key), value, ttl);
            log.debug("Redis SET key={} ttl={}", key, ttl);
        } catch (Exception ex) {
            log.warn("Redis SET failed for key={}: {}", key, ex.getMessage());
        }
    }

    /**
     * Stores a value without expiry.
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(buildKey(key), value);
            log.debug("Redis SET (no-ttl) key={}", key);
        } catch (Exception ex) {
            log.warn("Redis SET failed for key={}: {}", key, ex.getMessage());
        }
    }

    /**
     * Retrieves a value by key.
     */
    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key, Class<T> type) {
        try {
            Object value = redisTemplate.opsForValue().get(buildKey(key));
            return Optional.ofNullable(type.cast(value));
        } catch (Exception ex) {
            log.warn("Redis GET failed for key={}: {}", key, ex.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Deletes a single key.
     */
    public void delete(String key) {
        try {
            redisTemplate.delete(buildKey(key));
            log.debug("Redis DELETE key={}", key);
        } catch (Exception ex) {
            log.warn("Redis DELETE failed for key={}: {}", key, ex.getMessage());
        }
    }

    /**
     * Checks whether a key exists.
     */
    public boolean exists(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(buildKey(key)));
        } catch (Exception ex) {
            log.warn("Redis EXISTS check failed for key={}: {}", key, ex.getMessage());
            return false;
        }
    }

    /**
     * Sets the TTL on an existing key.
     */
    public void expire(String key, Duration ttl) {
        try {
            redisTemplate.expire(buildKey(key), ttl);
        } catch (Exception ex) {
            log.warn("Redis EXPIRE failed for key={}: {}", key, ex.getMessage());
        }
    }

    /**
     * Increments a counter (useful for rate limiting).
     */
    public Long increment(String key) {
        try {
            return redisTemplate.opsForValue().increment(buildKey(key));
        } catch (Exception ex) {
            log.warn("Redis INCREMENT failed for key={}: {}", key, ex.getMessage());
            return null;
        }
    }

    // ── Token Revocation (JWT Blacklist) ─────────────────────────────────────

    private static final String TOKEN_BLACKLIST_PREFIX = "session:blacklist:";

    /**
     * Adds a JWT token ID (jti) to the blacklist until its natural expiry.
     */
    public void blacklistToken(String jti, Duration remainingTtl) {
        set(TOKEN_BLACKLIST_PREFIX + jti, Boolean.TRUE, remainingTtl);
        log.info("JWT blacklisted — jti={}", jti);
    }

    /**
     * Returns {@code true} if the given JWT ID has been revoked.
     */
    public boolean isTokenBlacklisted(String jti) {
        return exists(TOKEN_BLACKLIST_PREFIX + jti);
    }

    // ── Key Utilities ────────────────────────────────────────────────────────

    private String buildKey(String key) {
        if (key.startsWith(KEY_PREFIX + ":")) return key;
        return KEY_PREFIX + ":" + key;
    }

    /**
     * Deletes all keys matching a pattern (use with caution in production).
     */
    public void deleteByPattern(String pattern) {
        try {
            Set<String> keys = redisTemplate.keys(buildKey(pattern) + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.debug("Redis deleted {} keys matching pattern={}", keys.size(), pattern);
            }
        } catch (Exception ex) {
            log.warn("Redis pattern delete failed for pattern={}: {}", pattern, ex.getMessage());
        }
    }
}
