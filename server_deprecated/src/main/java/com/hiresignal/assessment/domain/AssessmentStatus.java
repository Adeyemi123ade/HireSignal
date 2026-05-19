package com.hiresignal.assessment.domain;

/**
 * Lifecycle status of an assessment template.
 */
public enum AssessmentStatus {
    /** Still being drafted, not visible to candidates. */
    DRAFT,
    /** Live and ready for invitations. */
    PUBLISHED,
    /** No longer in use. */
    ARCHIVED
}
