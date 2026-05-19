package com.hiresignal.infrastructure.cloudinary;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Cloudinary infrastructure configuration.
 *
 * <p>Provides the Cloudinary SDK bean configured from application properties.
 * Supports all media operations: profile photos, certificates, verification documents,
 * and video assessment recordings.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class CloudinaryConfig {

    private final CloudinaryProperties properties;

    @Bean
    public Cloudinary cloudinary() {
        Map<String, Object> config = ObjectUtils.asMap(
                "cloud_name", properties.getCloudName(),
                "api_key",    properties.getApiKey(),
                "api_secret", properties.getApiSecret(),
                "secure",     true
        );
        log.info("Cloudinary configured for cloud: {}", properties.getCloudName());
        return new Cloudinary(config);
    }

    /**
     * Typed Cloudinary configuration properties.
     */
    @Component
    @ConfigurationProperties(prefix = "hiresignal.cloudinary")
    @lombok.Data
    public static class CloudinaryProperties {
        private String cloudName;
        private String apiKey;
        private String apiSecret;
        private boolean secure = true;
    }
}
