package com.hiresignal.infrastructure.config;

import com.hiresignal.security.config.HireSignalSecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * Spring MVC configuration for HireSignal.
 *
 * <p>Centralizes:
 * <ul>
 *   <li>API path versioning prefix ({@code /v1})</li>
 *   <li>CORS configuration (mirrors Security layer)</li>
 *   <li>Consistent content-type negotiation</li>
 *   <li>Static resource suppression (API-only backend)</li>
 * </ul>
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final HireSignalSecurityProperties securityProperties;

    /**
     * CORS configuration — mirrors {@code SecurityConfig} to ensure both
     * Spring MVC and Spring Security apply identical policies.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = securityProperties.getCors().getAllowedOrigins().split(",");
        registry.addMapping("/**")
                .allowedOriginPatterns(origins)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(securityProperties.getCors().isAllowCredentials())
                .maxAge(securityProperties.getCors().getMaxAgeSeconds());
    }

    /**
     * Suppress default view resolution — this is a pure API backend.
     */
    @Override
    public void configureDefaultServletHandling(DefaultServletHandlerConfigurer configurer) {
        // Intentionally not enabling default servlet — all responses are JSON
    }

    /**
     * Ensure JSON is the primary response format.
     */
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer
                .favorParameter(false)
                .ignoreAcceptHeader(false)
                .defaultContentType(MediaType.APPLICATION_JSON);
    }

    /**
     * Register path prefix for API versioning.
     * All controllers annotated with {@code @RestController} are prefixed with {@code /v1}.
     */
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/v1", c ->
                c.isAnnotationPresent(org.springframework.web.bind.annotation.RestController.class));
    }
}
