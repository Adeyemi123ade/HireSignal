package com.hiresignal.infrastructure.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * HTTP request correlation filter — the first filter in the chain.
 *
 * <p>Assigns a unique {@code X-Correlation-Id} to every incoming request and
 * populates the SLF4J MDC with structured context fields for log tracing.
 *
 * <p>MDC fields available in log patterns:
 * <ul>
 *   <li>{@code correlationId} — unique per-request UUID for distributed tracing</li>
 *   <li>{@code requestMethod} — HTTP method</li>
 *   <li>{@code requestPath} — request URI</li>
 *   <li>{@code requestIp} — client IP (X-Forwarded-For aware)</li>
 * </ul>
 *
 * <p>The correlation ID is also added to the response as {@code X-Correlation-Id}
 * so API consumers can include it in support requests.
 */
@Slf4j
@Component
@Order(1)
public class RequestCorrelationFilter extends OncePerRequestFilter {

    public static final String CORRELATION_ID_HEADER  = "X-Correlation-Id";
    public static final String MDC_CORRELATION_ID     = "correlationId";
    public static final String MDC_REQUEST_METHOD     = "requestMethod";
    public static final String MDC_REQUEST_PATH       = "requestPath";
    public static final String MDC_REQUEST_IP         = "requestIp";
    public static final String MDC_USER               = "user";

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String correlationId = resolveCorrelationId(request);
        String clientIp      = resolveClientIp(request);

        try {
            // Populate MDC for structured logging
            MDC.put(MDC_CORRELATION_ID, correlationId);
            MDC.put(MDC_REQUEST_METHOD, request.getMethod());
            MDC.put(MDC_REQUEST_PATH,   request.getRequestURI());
            MDC.put(MDC_REQUEST_IP,     clientIp);

            // Echo correlation ID back to the caller
            response.setHeader(CORRELATION_ID_HEADER, correlationId);

            log.debug("→ {} {} [ip={}] [correlationId={}]",
                    request.getMethod(), request.getRequestURI(), clientIp, correlationId);

            filterChain.doFilter(request, response);

            log.debug("← {} {} [status={}] [correlationId={}]",
                    request.getMethod(), request.getRequestURI(),
                    response.getStatus(), correlationId);

        } finally {
            // Critical: always clear MDC to prevent context leaking across thread-pool reuse
            MDC.clear();
        }
    }

    /**
     * Resolves or generates a correlation ID.
     * Accepts {@code X-Correlation-Id} from the upstream gateway if present.
     */
    private String resolveCorrelationId(HttpServletRequest request) {
        String incoming = request.getHeader(CORRELATION_ID_HEADER);
        return (incoming != null && !incoming.isBlank()) ? incoming : UUID.randomUUID().toString();
    }

    /**
     * Extracts the real client IP, respecting reverse proxy headers.
     */
    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        return (realIp != null && !realIp.isBlank()) ? realIp : request.getRemoteAddr();
    }
}
