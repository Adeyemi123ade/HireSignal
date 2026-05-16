package com.hiresignal.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hiresignal.auth.domain.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Authentication response returned after successful login, registration, or token refresh.
 *
 * <p>Contains both the access token and refresh token along with essential
 * user profile data needed by the frontend to initialize the session.
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Authentication tokens and user information")
public class AuthResponse {

    @Schema(description = "Short-lived JWT access token — include in Authorization: Bearer header")
    private final String accessToken;

    @Schema(description = "Long-lived refresh token — use to obtain a new access token")
    private final String refreshToken;

    @Schema(description = "Access token expiry in milliseconds from issuance", example = "900000")
    private final long accessTokenExpiresIn;

    @Schema(description = "Token type, always 'Bearer'", example = "Bearer")
    @Builder.Default
    private final String tokenType = "Bearer";

    // ── User Context ──────────────────────────────────────────────────────────

    @Schema(description = "User's UUID")
    private final UUID userId;

    @Schema(description = "User's email address")
    private final String email;

    @Schema(description = "User's full name")
    private final String fullName;

    @Schema(description = "User's avatar URL")
    private final String avatarUrl;

    @Schema(description = "User's platform role", example = "CANDIDATE")
    private final UserRole role;

    @Schema(description = "Whether the user's email is verified")
    private final boolean emailVerified;

    @Schema(description = "Whether this is the user's first login (triggers onboarding)")
    private final boolean isNewUser;

    @Schema(description = "Timestamp of the response")
    @Builder.Default
    private final Instant issuedAt = Instant.now();
}
