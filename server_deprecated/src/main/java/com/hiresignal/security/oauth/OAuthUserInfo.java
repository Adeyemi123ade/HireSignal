package com.hiresignal.security.oauth;

import lombok.Builder;
import lombok.Getter;

/**
 * Normalized OAuth2 user information extracted from any provider.
 *
 * <p>Provider-specific attributes (Google, LinkedIn, GitHub) are mapped into
 * this common structure so the {@link com.hiresignal.auth.service.AuthService}
 * doesn't need to know which provider was used.
 */
@Getter
@Builder
public class OAuthUserInfo {

    /** Provider-issued unique subject ID (e.g., Google sub, GitHub id). */
    private final String providerId;

    /** Verified email address from the provider. */
    private final String email;

    /** User's first name from the provider profile. */
    private final String firstName;

    /** User's last name from the provider profile. */
    private final String lastName;

    /** Profile picture URL from the provider (if available). */
    private final String avatarUrl;

    /** Whether the provider confirmed the email is verified. */
    private final boolean emailVerified;

    /** Full display name as returned by provider (fallback for firstName + lastName). */
    private final String displayName;

    /**
     * Derives a first name from the display name if provider doesn't supply it separately.
     */
    public String resolvedFirstName() {
        if (firstName != null && !firstName.isBlank()) return firstName;
        if (displayName != null && displayName.contains(" ")) {
            return displayName.substring(0, displayName.indexOf(' '));
        }
        return displayName != null ? displayName : "User";
    }

    /**
     * Derives a last name from the display name if provider doesn't supply it separately.
     */
    public String resolvedLastName() {
        if (lastName != null && !lastName.isBlank()) return lastName;
        if (displayName != null && displayName.contains(" ")) {
            return displayName.substring(displayName.indexOf(' ') + 1);
        }
        return "";
    }
}
