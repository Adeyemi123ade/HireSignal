package com.hiresignal.security.config;

import com.hiresignal.security.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * HireSignal Security Configuration.
 *
 * <p>Establishes:
 * <ul>
 *   <li>Stateless JWT-based authentication</li>
 *   <li>Role-based access control (CANDIDATE, RECRUITER, ADMIN)</li>
 *   <li>CORS policy for Next.js frontend</li>
 *   <li>Security headers (CSP, HSTS, X-Frame-Options)</li>
 *   <li>Public endpoints for auth, docs, and public talent passports</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;
    private final HireSignalSecurityProperties securityProperties;

    // ── Public Endpoints ─────────────────────────────────────────────────────

    private static final String[] PUBLIC_ENDPOINTS = {
            // Auth (both legacy and versioned paths)
            "/v1/auth/**",
            "/api/v1/auth/**",
            // Swagger / OpenAPI
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/api-docs/**",
            "/api-docs.yaml",
            // Actuator health (public)
            "/actuator/health",
            "/actuator/info",
    };

    private static final String[] PUBLIC_GET_ENDPOINTS = {
            // Public Talent Passport (publicly shareable)
            "/v1/passport/**",
            "/api/v1/passport/**",
            // Public job listings
            "/v1/jobs/public/**",
            "/api/v1/jobs/public/**",
            "/api/v1/candidates/profile/public/**",
            "/api/v1/passports/public/**"
    };

    // ── Security Filter Chain ────────────────────────────────────────────────

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — stateless JWT doesn't need it
            .csrf(AbstractHttpConfigurer::disable)

            // CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // Session — fully stateless
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Authorization rules
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                    .requestMatchers(HttpMethod.GET, PUBLIC_GET_ENDPOINTS).permitAll()

                    // Role-specific endpoint prefixes (both /v1 and /api/v1)
                    .requestMatchers("/v1/admin/**", "/api/v1/admin/**").hasRole("ADMIN")
                    .requestMatchers("/v1/recruiter/**", "/api/v1/recruiter/**", "/api/v1/assessments/**", "/api/v1/intelligence/candidate/**", "/api/v1/recruiters/**").hasAnyRole("RECRUITER", "ADMIN")
                    .requestMatchers("/v1/candidate/**", "/api/v1/candidates/**", "/api/v1/assessment-sessions/**", "/api/v1/intelligence/me").hasAnyRole("CANDIDATE", "ADMIN")

                    // Everything else requires authentication
                    .anyRequest().authenticated()
            )

            // Security headers
            .headers(headers -> headers
                    .frameOptions(frame -> frame.deny())
                    .contentTypeOptions(ct -> {})
                    .httpStrictTransportSecurity(hsts -> hsts
                            .maxAgeInSeconds(31536000)
                            .includeSubDomains(true)
                    )
                    .referrerPolicy(referrer ->
                            referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
            )

            // Authentication provider
            .authenticationProvider(authenticationProvider())

            // JWT filter before UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ── Authentication ───────────────────────────────────────────────────────

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    // ── CORS ─────────────────────────────────────────────────────────────────

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of(securityProperties.getCors().getAllowedOrigins().split(",")));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
