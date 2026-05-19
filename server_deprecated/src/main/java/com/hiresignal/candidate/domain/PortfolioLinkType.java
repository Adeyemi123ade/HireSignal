package com.hiresignal.candidate.domain;

/**
 * Classification of a candidate's portfolio or external link entry.
 */
public enum PortfolioLinkType {
    PROJECT,
    PUBLICATION,
    AWARD,
    OPEN_SOURCE,
    OTHER;

    /** @return a user-friendly label for UI display. */
    public String displayLabel() {
        return switch (this) {
            case PROJECT      -> "Personal Project";
            case PUBLICATION  -> "Publication";
            case AWARD        -> "Award & Recognition";
            case OPEN_SOURCE  -> "Open Source Contribution";
            case OTHER        -> "Other";
        };
    }
}
