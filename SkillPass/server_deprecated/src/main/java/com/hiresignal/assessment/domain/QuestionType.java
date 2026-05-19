package com.hiresignal.assessment.domain;

/**
 * Supported types of assessment questions.
 */
public enum QuestionType {
    /** Multiple Choice Question with one or more correct answers. */
    MCQ,
    /** Complex scenario requiring logical analysis. */
    SCENARIO,
    /** Code-based or specific engineering technical question. */
    TECHNICAL,
    /** Personality or soft-skill related question. */
    BEHAVIORAL,
    /** Question requiring a recorded video response. */
    VIDEO_RESPONSE
}
