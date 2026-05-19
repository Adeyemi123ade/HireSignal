package com.hiresignal.candidate.domain;

/**
 * Controls the discoverability of a candidate profile on the HireSignal platform.
 *
 * <p>Visibility is candidate-controlled and can be updated at any time
 * from the profile settings.
 */
public enum CandidateVisibility {

    /**
     * Profile is visible to all authenticated recruiters.
     * Default for new candidates after onboarding.
     */
    PUBLIC,

    /**
     * Profile is hidden from recruiter searches.
     * Candidate can still apply to jobs but won't appear in talent pools.
     */
    PRIVATE,

    /**
     * Profile is visible only to recruiters after the candidate has
     * completed identity verification. Signals high-trust profiles.
     */
    VERIFIED_ONLY
}
