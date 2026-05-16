package com.hiresignal.candidate.domain;

/**
 * Proficiency level for a candidate skill.
 */
public enum SkillLevel {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED,
    EXPERT;

    /** @return a UI-friendly display label. */
    public String displayLabel() {
        return switch (this) {
            case BEGINNER     -> "Beginner (0–1 years)";
            case INTERMEDIATE -> "Intermediate (1–3 years)";
            case ADVANCED     -> "Advanced (3–6 years)";
            case EXPERT       -> "Expert (6+ years)";
        };
    }
}
