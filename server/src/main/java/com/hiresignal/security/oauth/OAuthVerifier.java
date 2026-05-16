package com.hiresignal.security.oauth;

import com.hiresignal.auth.domain.AuthProvider;

/**
 * Strategy port interface for OAuth2 provider token verification.
 *
 * <p>Each OAuth2 provider (Google, LinkedIn, GitHub) implements this interface
 * to verify provider tokens and extract user information. The implementation is
 * selected at runtime based on the {@link AuthProvider} enum.
 *
 * <p>Follows the adapter/port pattern — the auth service depends on this
 * interface, not on any specific provider SDK.
 */
public interface OAuthVerifier {

    /**
     * Returns the {@link AuthProvider} this verifier handles.
     */
    AuthProvider getProvider();

    /**
     * Verifies the provider token and extracts normalized user information.
     *
     * @param providerToken the access token or ID token from the OAuth2 provider
     * @return normalized {@link OAuthUserInfo} containing verified user data
     * @throws com.hiresignal.common.exception.UnauthorizedException if the token is invalid
     * @throws com.hiresignal.common.exception.ServiceUnavailableException if the provider is unreachable
     */
    OAuthUserInfo verify(String providerToken);
}
