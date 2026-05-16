package com.hiresignal;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * HireSignal Backend — Application Entry Point.
 *
 * <p>AI-Powered Trust Intelligence Hiring Platform.
 * Verifies professional competency and improves recruiter confidence
 * through skill assessments, identity verification, and trust scoring.
 */
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAwareImpl")
@EnableCaching
@EnableAsync
@EnableScheduling
@ConfigurationPropertiesScan
@OpenAPIDefinition(
        info = @Info(
                title = "HireSignal API",
                version = "1.0.0",
                description = """
                        HireSignal is an AI-powered trust intelligence hiring platform that verifies
                        professional competency and improves recruiter confidence in hiring decisions.
                        
                        **Key capabilities:**
                        - Candidate verification & trust scoring
                        - AI-driven competency assessments
                        - Public Talent Passport
                        - Recruiter talent discovery & hiring pipeline
                        """,
                contact = @Contact(name = "HireSignal Engineering", email = "engineering@hiresignal.com"),
                license = @License(name = "Proprietary", url = "https://hiresignal.com")
        )
)
public class HireSignalApplication {

    public static void main(String[] args) {
        SpringApplication.run(HireSignalApplication.class, args);
    }
}
