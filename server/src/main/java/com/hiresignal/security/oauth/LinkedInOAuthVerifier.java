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
 * LinkedIn OAuth2 token verifier.
 *
 * <p>Verifies LinkedIn access tokens by calling the LinkedIn OpenID Connect
 * userinfo endpoint. This requires the {@code openid}, {@code profile},
 * and {@code email} scopes to be granted by the user.
 *
 * <p><b>LinkedIn UserInfo (OIDC):</b>
 * {@code https://api.linkedin.com/v2/userinfo}
 *
 * <p><b>Required OAuth2 scopes:</b> {@code openid profile email}
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LinkedInOAuthVerifier implements OAuthVerifier {

    private static final String LINKEDIN_USERINFO_URL = "https://api.linkedin.com/v2/userinfo";

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Override
    public AuthProvider getProvider() {
        return AuthProvider.LINKEDIN;
    }

    @Override
    public OAuthUserInfo verify(String accessToken) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(LINKEDIN_USERINFO_URL))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 401) {
                throw new UnauthorizedException("INVALID_LINKEDIN_TOKEN",
                        "LinkedIn access token is invalid or expired.");
            }
            if (response.statusCode() != 200) {
                throw new ServiceUnavailableException("LINKEDIN_OAUTH",
                        "LinkedIn API returned an unexpected error.");
            }

            JsonNode json = objectMapper.readTree(response.body());

            String sub       = json.path("sub").asText();
            String email     = json.path("email").asText();
            String firstName = json.path("given_name").asText();
            String lastName  = json.path("family_name").asText();
            String name      = json.path("name").asText(firstName + " " + lastName);
            String picture   = json.path("picture").asText(null);
            boolean verified = json.path("email_verified").asBoolean(false);

            if (sub.isBlank() || email.isBlank()) {
                throw new UnauthorizedException("LINKEDIN_MISSING_CLAIMS",
                        "LinkedIn token is missing required claims. Ensure 'openid profile email' scopes are granted.");
            }

            return OAuthUserInfo.builder()
                    .providerId(sub)
                    .email(email)
                    .firstName(firstName)
                    .lastName(lastName)
                    .displayName(name)
                    .avatarUrl(picture)
                    .emailVerified(verified)
                    .build();

        } catch (UnauthorizedException | ServiceUnavailableException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("LinkedIn OAuth verification error: {}", ex.getMessage(), ex);
            throw new ServiceUnavailableException("LINKEDIN_OAUTH",
                    "Unable to verify LinkedIn credentials. Please try again.");
        }
    }
}
