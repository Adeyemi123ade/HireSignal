package com.hiresignal.infrastructure.ai;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Typed configuration properties for AI service integrations.
 * Bound from {@code hiresignal.ai.*} in application.yml.
 *
 * <p>HireSignal supports multiple AI providers (OpenAI, Anthropic) for:
 * <ul>
 *   <li>Assessment question generation</li>
 *   <li>Competency evaluation and scoring</li>
 *   <li>Career recommendations</li>
 *   <li>Trust signal analysis</li>
 *   <li>Recruiter insights</li>
 * </ul>
 */
@Data
@Component
@ConfigurationProperties(prefix = "hiresignal.ai")
public class AiProperties {

    /**
     * Active AI provider: "openai" or "anthropic"
     */
    private String provider = "openai";

    private final OpenAiProperties openai = new OpenAiProperties();
    private final AnthropicProperties anthropic = new AnthropicProperties();

    @Data
    public static class OpenAiProperties {
        private String apiKey;
        private String baseUrl = "https://api.openai.com/v1";
        private String model = "gpt-4o";
        private int timeoutSeconds = 60;
        private double temperature = 0.7;
        private int maxTokens = 4096;
    }

    @Data
    public static class AnthropicProperties {
        private String apiKey;
        private String baseUrl = "https://api.anthropic.com";
        private String model = "claude-3-5-sonnet-20241022";
        private int timeoutSeconds = 60;
        private int maxTokens = 4096;
    }
}
