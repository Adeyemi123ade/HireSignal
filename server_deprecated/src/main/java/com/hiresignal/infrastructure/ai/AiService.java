package com.hiresignal.infrastructure.ai;

import java.util.concurrent.CompletableFuture;

/**
 * AI Service port (interface) for all AI-powered operations across HireSignal.
 *
 * <p>This interface decouples the business domain from specific AI providers.
 * Implementations can target OpenAI, Anthropic, or any compatible LLM provider.
 *
 * <p>All operations return {@link CompletableFuture} to support non-blocking AI calls
 * without tying up request threads during inference latency.
 *
 * <p><b>Concrete implementations are added in Batch 5 — AI Integration.</b>
 */
public interface AiService {

    /**
     * Generates assessment questions for a given skill domain.
     *
     * @param domain      skill domain (e.g., "Backend Engineering", "Product Management")
     * @param level       proficiency level (e.g., "junior", "mid", "senior")
     * @param questionCount number of questions to generate
     * @return JSON string containing the generated question set
     */
    CompletableFuture<String> generateAssessmentQuestions(String domain, String level, int questionCount);

    /**
     * Evaluates a candidate's assessment responses and produces a competency report.
     *
     * @param candidateId UUID of the candidate
     * @param assessmentId UUID of the assessment session
     * @param responsesJson JSON string of candidate responses
     * @return JSON string containing the competency evaluation
     */
    CompletableFuture<String> evaluateAssessmentResponses(String candidateId, String assessmentId,
                                                           String responsesJson);

    /**
     * Generates AI-powered career recommendations for a candidate.
     *
     * @param candidateProfileJson JSON representation of the candidate's profile and scores
     * @return JSON string containing career path recommendations
     */
    CompletableFuture<String> generateCareerRecommendations(String candidateProfileJson);

    /**
     * Analyzes trust signals and computes a composite trust score.
     *
     * @param trustSignalsJson JSON representation of collected trust signals
     * @return computed trust score (0–100)
     */
    CompletableFuture<Integer> computeTrustScore(String trustSignalsJson);

    /**
     * Generates recruiter-facing insights about a candidate based on assessment data.
     *
     * @param candidateId UUID of the candidate
     * @param recruiterContext optional context about the recruiter's requirements
     * @return JSON string containing recruiter-specific insights
     */
    CompletableFuture<String> generateRecruiterInsights(String candidateId, String recruiterContext);
}
