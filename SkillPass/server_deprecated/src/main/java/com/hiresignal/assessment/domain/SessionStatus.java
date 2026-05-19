package com.hiresignal.assessment.domain;

import lombok.Getter;

/**
 * Status of an active assessment session.
 */
@Getter
public enum SessionStatus {
    /** Candidate has been invited but not yet started. */
    INVITED,
    /** Candidate has opened the session but not answered yet. */
    STARTED,
    /** Session is currently active with saved progress. */
    IN_PROGRESS,
    /** Candidate has temporarily paused the session. */
    PAUSED,
    /** Session successfully submitted by the candidate. */
    SUBMITTED,
    /** Session ended automatically due to time limit. */
    TIMED_OUT,
    /** Candidate left the session without submitting. */
    ABANDONED,
    /** Evaluation complete (scores and AI report generated). */
    EVALUATED;

    public boolean isActive() {
        return this == STARTED || this == IN_PROGRESS || this == PAUSED;
    }

    public boolean isTerminal() {
        return this == SUBMITTED || this == TIMED_OUT || this == ABANDONED || this == EVALUATED;
    }
}
