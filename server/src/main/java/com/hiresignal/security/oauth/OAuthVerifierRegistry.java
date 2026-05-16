package com.hiresignal.security.oauth;

import com.hiresignal.auth.domain.AuthProvider;
import com.hiresignal.common.exception.UnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * OAuth2 verifier registry — selects the correct provider implementation at runtime.
 *
 * <p>Uses the Strategy pattern via Spring's dependency injection.
 * All {@link OAuthVerifier} implementations are auto-collected and indexed
 * by their {@link AuthProvider} type.
 *
 * <p>This is the only class the auth service needs to know about for OAuth2.
 */
@Slf4j
@Service
public class OAuthVerifierRegistry {

    private final Map<AuthProvider, OAuthVerifier> verifiers;

    /**
     * Spring injects all {@link OAuthVerifier} beans — one per provider.
     */
    public OAuthVerifierRegistry(List<OAuthVerifier> verifierList) {
        this.verifiers = verifierList.stream()
                .collect(Collectors.toMap(OAuthVerifier::getProvider, Function.identity()));
        log.info("OAuthVerifierRegistry initialized with providers: {}", this.verifiers.keySet());
    }

    /**
     * Verifies a provider token using the appropriate provider implementation.
     *
     * @param provider      the OAuth2 provider
     * @param providerToken the provider access/ID token
     * @return normalized {@link OAuthUserInfo}
     * @throws UnauthorizedException if no verifier is registered for the provider
     */
    public OAuthUserInfo verify(AuthProvider provider, String providerToken) {
        OAuthVerifier verifier = verifiers.get(provider);
        if (verifier == null) {
            throw new UnauthorizedException("UNSUPPORTED_OAUTH_PROVIDER",
                    "OAuth2 provider '" + provider + "' is not supported.");
        }
        log.debug("OAuth verification — provider={}", provider);
        return verifier.verify(providerToken);
    }

    /**
     * @return {@code true} if a verifier is registered for the given provider.
     */
    public boolean supports(AuthProvider provider) {
        return verifiers.containsKey(provider);
    }
}
