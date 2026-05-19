package com.hiresignal.recruiter.domain;

/**
 * Status of a job posting.
 */
public enum JobStatus {
    /** Still being edited, not visible to candidates. */
    DRAFT,
    /** Live and accepting applications. */
    OPEN,
    /** No longer accepting new applications. */
    CLOSED,
    /** Hidden from public views. */
    ARCHIVED
}
