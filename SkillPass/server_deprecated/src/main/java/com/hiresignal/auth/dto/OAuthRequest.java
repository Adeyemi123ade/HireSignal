package com.hiresignal.auth.dto;

import com.hiresignal.auth.domain.AuthProvider;
import com.hiresignal.auth.domain.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Request DTO for OAuth2 authentication flow.
 *
 * <p>After the frontend completes the OAuth2 provider flow and receives the
 * provider access token, it sends that token here for server-side verification
 * and HireSignal JWT issuance.
 *
 * <p>Flow:
 * <ol>
 *   <li>Frontend initiates OAuth2 with provider (Google/LinkedIn/GitHub)</li>
 *   <li>Provider redirects with authorization code</li>
 *   <li>Frontend exchanges code for provider access token (client-side or server-side)</li>
 *   <li>Frontend sends token to this endpoint</li>
 *   <li>Backend verifies with provider, creates/updates user, returns HireSignal JWT</li>
 * </ol>
 */
@Data
@Schema(description = "OAuth2 authentication request")
public class OAuthRequest {

    @Schema(description = "OAuth2 provider", example = "GOOGLE")
    @NotNull(message = "Provider is required")
    private AuthProvider provider;

    @Schema(description = "OAuth2 access token or ID token received from the provider")
    @NotBlank(message = "Provider token is required")
    private String providerToken;

    @Schema(description = "Requested platform role — required only for first-time registration", example = "CANDIDATE")
    private UserRole role;
}
