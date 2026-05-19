package com.hiresignal.security.oauth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hiresignal.auth.domain.AuthProvider;
import com.hiresignal.common.exception.ServiceUnavailableException;
import com.hiresignal.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Google OAuth2 token verifier.
 *
 * <p>Verifies Google ID tokens by calling Google's tokeninfo endpoint.
 * In production, use the Google Auth Library for cryptographic verification
 * instead of the HTTP call (avoids network latency on the critical auth path).
 *
 * <p><b>Google Token Verification URL:</b>
 * {@code https://oauth2.googleapis.com/tokeninfo?id_token=<TOKEN>}
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GoogleOAuthVerifier implements OAuthVerifier {

    private static final String GOOGLE_TOKEN_INFO_URL =
            "https://oauth2.googleapis.com/tokeninfo?id_token=";
    private static final String GOOGLE_USERINFO_URL =
            "https://www.googleapis.com/oauth2/v3/userinfo";

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Override
    public AuthProvider getProvider() {
        return AuthProvider.GOOGLE;
    }

    @Override
    public OAuthUserInfo verify(String idToken) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GOOGLE_TOKEN_INFO_URL + idToken))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("Google token verification failed — status={}", response.statusCode());
                throw new UnauthorizedException("INVALID_GOOGLE_TOKEN",
                        "Google authentication token is invalid or expired.");
            }

            JsonNode json = objectMapper.readTree(response.body());

            String email     = json.path("email").asText();
            boolean verified = json.path("email_verified").asBoolean(false);
            String sub       = json.path("sub").asText();
            String name      = json.path("name").asText();
            String given     = json.path("given_name").asText();
            String family    = json.path("family_name").asText();
            String picture   = json.path("picture").asText(null);

            if (email.isBlank() || sub.isBlank()) {
                throw new UnauthorizedException("GOOGLE_MISSING_CLAIMS",
                        "Google token is missing required claims (email, sub).");
            }

            return OAuthUserInfo.builder()
                    .providerId(sub)
                    .email(email)
                    .firstName(given)
                    .lastName(family)
                    .displayName(name)
                    .avatarUrl(picture)
                    .emailVerified(verified)
                    .build();

        } catch (UnauthorizedException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Google OAuth verification error: {}", ex.getMessage(), ex);
            throw new ServiceUnavailableException("GOOGLE_OAUTH",
                    "Unable to verify Google credentials. Please try again.");
        }
    }
}
