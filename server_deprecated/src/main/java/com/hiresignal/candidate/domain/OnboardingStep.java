package com.hiresignal.candidate.domain;

/**
 * Ordered steps in the candidate onboarding flow.
 *
 * <p>Steps are progressed sequentially. Each step must be validated
 * before advancing to the next.
 */
public enum OnboardingStep {

    /** Step 1: Basic personal information (name, location, headline). */
    PERSONAL_INFO,

    /** Step 2: Skill selection from the taxonomy. */
    SKILLS_SELECTION,

    /** Step 3: Extended profile (bio, experience, salary prefs). */
    PROFILE_DETAILS,

    /** Step 4: Government ID and face verification submission. */
    IDENTITY_VERIFICATION,

    /** Step 5: Portfolio links (GitHub, LinkedIn, projects). */
    PORTFOLIO_LINKS,

    /** Step 6: Visibility and discovery settings. */
    VISIBILITY_SETTINGS,

    /** Final state — onboarding fully complete. */
    COMPLETED;

    /** @return whether this step precedes the given step. */
    public boolean isBefore(OnboardingStep other) {
        return this.ordinal() < other.ordinal();
    }

    /** @return the next onboarding step, or {@code COMPLETED} if already at the end. */
    public OnboardingStep next() {
        OnboardingStep[] values = values();
        int nextIndex = this.ordinal() + 1;
        return nextIndex < values.length ? values[nextIndex] : COMPLETED;
    }

    /** @return {@code true} if this is the final step. */
    public boolean isCompleted() {
        return this == COMPLETED;
    }
}
