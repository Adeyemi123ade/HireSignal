package com.hiresignal.passport.domain;

/**
 * Visibility levels for the public talent passport.
 */
public enum PassportVisibility {
    /** Only visible to the candidate. */
    PRIVATE,
    /** Visible to all authenticated recruiters on HireSignal. */
    RECRUITERS,
    /** Publicly accessible to anyone with the shareable link. */
    PUBLIC
}
