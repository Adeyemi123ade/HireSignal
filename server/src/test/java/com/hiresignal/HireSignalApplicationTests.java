package com.hiresignal;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

/**
 * Application context load test — verifies the entire Spring context wires correctly.
 *
 * <p>This is the primary smoke test for the HireSignal backend.
 * It should pass before any feature work begins.
 */
@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:tc:postgresql:16:///hiresignal_test",
        "spring.datasource.driver-class-name=org.testcontainers.jdbc.ContainerDatabaseDriver",
        "spring.flyway.enabled=true",
        "spring.data.redis.host=localhost",
        "spring.data.redis.port=6379",
        "hiresignal.jwt.secret=test-secret-key-that-is-long-enough-for-testing-purposes-only",
        "hiresignal.cloudinary.cloud-name=test",
        "hiresignal.cloudinary.api-key=test",
        "hiresignal.cloudinary.api-secret=test",
        "hiresignal.ai.openai.api-key=test"
})
class HireSignalApplicationTests {

    @Test
    void contextLoads() {
        // Verify Spring context starts without errors
    }
}
