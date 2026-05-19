package com.hiresignal.security.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Typed configuration properties for HireSignal security settings.
 * Bound from {@code hiresignal.jwt.*} and {@code hiresignal.cors.*} in application.yml.
 */
@Data
@Component
@ConfigurationProperties(prefix = "hiresignal")
public class HireSignalSecurityProperties {

    private final Jwt jwt = new Jwt();
    private final Cors cors = new Cors();

    @Data
    public static class Jwt {
        private String secret;
        private long accessTokenExpiryMs = 900_000L;   // 15 minutes
        private long refreshTokenExpiryMs = 604_800_000L; // 7 days
        private String issuer = "hiresignal.com";
    }

    @Data
    public static class Cors {
        private String allowedOrigins = "http://localhost:3000";
        private String allowedMethods = "GET,POST,PUT,PATCH,DELETE,OPTIONS";
        private String allowedHeaders = "*";
        private boolean allowCredentials = true;
        private long maxAgeSeconds = 3600L;
    }
}
