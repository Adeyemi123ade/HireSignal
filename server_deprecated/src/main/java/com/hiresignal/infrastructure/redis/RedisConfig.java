package com.hiresignal.infrastructure.redis;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.SimpleCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Redis infrastructure configuration.
 *
 * <p>Provides:
 * <ul>
 *   <li>A type-safe {@link RedisTemplate} with JSON serialization</li>
 *   <li>A {@link RedisCacheManager} with domain-specific TTL policies</li>
 *   <li>Graceful cache error handling (non-fatal cache misses)</li>
 * </ul>
 */
@Slf4j
@Configuration
public class RedisConfig implements CachingConfigurer {

    // ── Cache Names ──────────────────────────────────────────────────────────

    public static final String CACHE_TALENT_PASSPORT = "talentPassport";
    public static final String CACHE_JOB_LISTINGS    = "jobListings";
    public static final String CACHE_USER_PROFILE    = "userProfile";
    public static final String CACHE_ASSESSMENTS     = "assessments";
    public static final String CACHE_TRUST_SCORES    = "trustScores";
    public static final String CACHE_AI_REPORTS      = "aiReports";

    // ── RedisTemplate ────────────────────────────────────────────────────────

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(redisObjectMapper());

        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);
        template.setDefaultSerializer(jsonSerializer);
        template.afterPropertiesSet();

        return template;
    }

    // ── Cache Manager ────────────────────────────────────────────────────────

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {
        RedisCacheConfiguration defaultConfig = defaultCacheConfiguration(Duration.ofMinutes(10));

        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();
        // Domain-specific TTLs
        cacheConfigs.put(CACHE_TALENT_PASSPORT, defaultCacheConfiguration(Duration.ofHours(1)));
        cacheConfigs.put(CACHE_JOB_LISTINGS,    defaultCacheConfiguration(Duration.ofMinutes(5)));
        cacheConfigs.put(CACHE_USER_PROFILE,    defaultCacheConfiguration(Duration.ofMinutes(30)));
        cacheConfigs.put(CACHE_ASSESSMENTS,     defaultCacheConfiguration(Duration.ofHours(6)));
        cacheConfigs.put(CACHE_TRUST_SCORES,    defaultCacheConfiguration(Duration.ofMinutes(15)));
        cacheConfigs.put(CACHE_AI_REPORTS,      defaultCacheConfiguration(Duration.ofHours(24)));

        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .transactionAware()
                .build();
    }

    // ── Error Handling ───────────────────────────────────────────────────────

    /**
     * Log cache errors but do not propagate them — cache failures must never break business logic.
     */
    @Override
    @Bean
    public CacheErrorHandler errorHandler() {
        return new SimpleCacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException ex, org.springframework.cache.Cache cache, Object key) {
                log.warn("Cache GET error — cache={} key={}: {}", cache.getName(), key, ex.getMessage());
            }

            @Override
            public void handleCachePutError(RuntimeException ex, org.springframework.cache.Cache cache, Object key, Object value) {
                log.warn("Cache PUT error — cache={} key={}: {}", cache.getName(), key, ex.getMessage());
            }

            @Override
            public void handleCacheEvictError(RuntimeException ex, org.springframework.cache.Cache cache, Object key) {
                log.warn("Cache EVICT error — cache={} key={}: {}", cache.getName(), key, ex.getMessage());
            }
        };
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private RedisCacheConfiguration defaultCacheConfiguration(Duration ttl) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(ttl)
                .disableCachingNullValues()
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new GenericJackson2JsonRedisSerializer(redisObjectMapper())));
    }

    private ObjectMapper redisObjectMapper() {
        return JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .activateDefaultTyping(
                        com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator.builder()
                                .allowIfBaseType(Object.class)
                                .build(),
                        ObjectMapper.DefaultTyping.NON_FINAL,
                        JsonTypeInfo.As.PROPERTY)
                .build();
    }
}
