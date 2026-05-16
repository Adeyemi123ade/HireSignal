package com.hiresignal.recruiter.domain;

/**
 * Lifecycle status of a job application.
 */
public enum ApplicationStatus {
    /** Initial state after submission. */
    PENDING,
    /** Recruiter is looking at the application. */
    REVIEWING,
    /** Candidate is currently taking a required assessment. */
    ASSESSING,
    /** Candidate invited for an interview. */
    INTERVIEWING,
    /** Offer extended to the candidate. */
    OFFERED,
    /** Candidate hired for the role. */
    HIRED,
    /** Candidate rejected by recruiter. */
    REJECTED,
    /** Candidate withdrew their application. */
    WITHDRAWN
}
