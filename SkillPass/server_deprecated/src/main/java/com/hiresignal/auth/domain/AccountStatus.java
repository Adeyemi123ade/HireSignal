package com.hiresignal.auth.domain;

/**
 * Account lifecycle states for a HireSignal user.
 *
 * <p>Controls whether a user can authenticate and what actions they can take:
 * <ul>
 *   <li>{@code PENDING_VERIFICATION} — registered but email not yet confirmed</li>
 *   <li>{@code ACTIVE} — fully verified and operational</li>
 *   <li>{@code SUSPENDED} — temporarily restricted by admin action</li>
 *   <li>{@code DEACTIVATED} — self-requested account closure</li>
 *   <li>{@code BANNED} — permanently banned due to fraud/policy violation</li>
 * </ul>
 */
public enum AccountStatus {

    PENDING_VERIFICATION,
    ACTIVE,
    SUSPENDED,
    DEACTIVATED,
    BANNED;

    /**
     * @return {@code true} if the account is allowed to authenticate.
     */
    public boolean canAuthenticate() {
        return this == ACTIVE;
    }

    /**
     * @return {@code true} if the account is in a restricted (non-active) state.
     */
    public boolean isRestricted() {
        return this != ACTIVE && this != PENDING_VERIFICATION;
    }
}
