package com.hiresignal.intelligence.domain;

/**
 * Categorical levels of competency based on assessment scores.
 */
public enum CompetencyLevel {
    /** Lacks basic knowledge in the domain. */
    NOVICE,
    /** Has foundational knowledge but needs supervision. */
    INTERMEDIATE,
    /** Capable of performing most tasks independently. */
    PROFICIENT,
    /** Deep knowledge and ability to mentor others. */
    EXPERT,
    /** Exceptional knowledge, industry leader level. */
    MASTERY
}
