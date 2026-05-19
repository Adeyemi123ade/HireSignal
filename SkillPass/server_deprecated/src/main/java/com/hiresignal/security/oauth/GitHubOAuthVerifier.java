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
 * GitHub OAuth2 token verifier.
 *
 * <p>Verifies GitHub access tokens by calling the GitHub user API.
 * GitHub tokens are access tokens (not ID tokens) — verification is done
 * by successfully calling the authenticated {@code /user} endpoint.
 *
 * <p><b>GitHub User API:</b> {@code https://api.github.com/user}
 * <b>GitHub Emails API:</b> {@code https://api.github.com/user/emails}
 * (required because GitHub users may have a private primary email)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GitHubOAuthVerifier implements OAuthVerifier {

    private static final String GITHUB_USER_URL   = "https://api.github.com/user";
    private static final String GITHUB_EMAILS_URL = "https://api.github.com/user/emails";

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Override
    public AuthProvider getProvider() {
        return AuthProvider.GITHUB;
    }

    @Override
    public OAuthUserInfo verify(String accessToken) {
        try {
            // Fetch user profile
            JsonNode user = callGitHub(GITHUB_USER_URL, accessToken);

            String providerId = user.path("id").asText();
            String name       = user.path("name").asText(user.path("login").asText());
            String avatar     = user.path("avatar_url").asText(null);

            if (providerId.isBlank()) {
                throw new UnauthorizedException("INVALID_GITHUB_TOKEN",
                        "GitHub authentication token is invalid.");
            }

            // Fetch verified primary email (may not be in user profile if private)
            String email = resolveGitHubEmail(user, accessToken);

            String firstName = name.contains(" ") ? name.substring(0, name.indexOf(' ')) : name;
            String lastName  = name.contains(" ") ? name.substring(name.indexOf(' ') + 1) : "";

            return OAuthUserInfo.builder()
                    .providerId(providerId)
                    .email(email)
                    .firstName(firstName)
                    .lastName(lastName)
                    .displayName(name)
                    .avatarUrl(avatar)
                    .emailVerified(true) // GitHub primary emails are verified
                    .build();

        } catch (UnauthorizedException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("GitHub OAuth verification error: {}", ex.getMessage(), ex);
            throw new ServiceUnavailableException("GITHUB_OAUTH",
                    "Unable to verify GitHub credentials. Please try again.");
        }
    }

    private String resolveGitHubEmail(JsonNode user, String accessToken) throws Exception {
        // Try public email first
        String publicEmail = user.path("email").asText(null);
        if (publicEmail != null && !publicEmail.isBlank()) return publicEmail;

        // Fall back to emails API for private primary email
        JsonNode emails = callGitHub(GITHUB_EMAILS_URL, accessToken);
        for (JsonNode emailObj : emails) {
            if (emailObj.path("primary").asBoolean() && emailObj.path("verified").asBoolean()) {
                return emailObj.path("email").asText();
            }
        }
        throw new UnauthorizedException("GITHUB_NO_EMAIL",
                "No verified email found in your GitHub account. Please make your primary email public.");
    }

    private JsonNode callGitHub(String url, String accessToken) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "token " + accessToken)
                .header("Accept", "application/vnd.github.v3+json")
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 401) {
            throw new UnauthorizedException("INVALID_GITHUB_TOKEN",
                    "GitHub access token is invalid or expired.");
        }
        if (response.statusCode() != 200) {
            throw new ServiceUnavailableException("GITHUB_OAUTH",
                    "GitHub API returned an unexpected error.");
        }

        return objectMapper.readTree(response.body());
    }
}
