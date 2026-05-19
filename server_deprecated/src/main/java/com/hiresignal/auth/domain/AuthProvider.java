package com.hiresignal.auth.domain;

/**
 * OAuth2 authentication provider identifiers.
 *
 * <p>Used to distinguish the authentication origin for a user account.
 * A user registered via {@code LOCAL} has a password stored in the database.
 * OAuth users authenticate via the provider and have no local password.
 */
public enum AuthProvider {

    /** Email + password authentication (locally stored credentials). */
    LOCAL,

    /** Google OAuth2 — uses Google account identity. */
    GOOGLE,

    /** LinkedIn OAuth2 — uses LinkedIn professional identity. */
    LINKEDIN,

    /** GitHub OAuth2 — preferred by technical candidates. */
    GITHUB;

    /**
     * Returns {@code true} if this is an OAuth2 (social login) provider.
     */
    public boolean isOAuth() {
        return this != LOCAL;
    }
}
