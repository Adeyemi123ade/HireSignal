package com.hiresignal.infrastructure.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;

/**
 * Application startup listener that logs a clean, structured startup banner
 * with all key configuration details after the Spring context is fully ready.
 *
 * <p>Fires on {@link ApplicationReadyEvent} — after all beans are initialized,
 * Flyway migrations completed, and the HTTP server is accepting requests.
 */
@Slf4j
@Component
public class ApplicationStartupListener {

    private final Environment env;

    public ApplicationStartupListener(Environment env) {
        this.env = env;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        String host = resolveHost();
        String port = env.getProperty("server.port", "8080");
        String contextPath = env.getProperty("server.servlet.context-path", "/api");
        String profiles = Arrays.toString(env.getActiveProfiles());

        log.info("""
                
                ╔══════════════════════════════════════════════════════════╗
                ║              HireSignal Backend — READY                  ║
                ╚══════════════════════════════════════════════════════════╝
                  Application : HireSignal Backend
                  Profiles    : {}
                  Host        : http://{}:{}{}
                  Swagger UI  : http://{}:{}{}/swagger-ui.html
                  API Docs    : http://{}:{}{}/api-docs
                  Actuator    : http://{}:{}{}/actuator/health
                ──────────────────────────────────────────────────────────
                """,
                profiles,
                host, port, contextPath,
                host, port, contextPath,
                host, port, contextPath,
                host, port, contextPath
        );
    }

    private String resolveHost() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return "localhost";
        }
    }
}
