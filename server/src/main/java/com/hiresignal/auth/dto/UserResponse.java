package com.hiresignal.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hiresignal.auth.domain.AccountStatus;
import com.hiresignal.auth.domain.AuthProvider;
import com.hiresignal.auth.domain.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Lightweight user profile response DTO.
 *
 * <p>Returned by {@code GET /auth/me} — provides the current authenticated user's
 * profile information without sensitive fields (password hash, tokens).
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Authenticated user's profile information")
public class UserResponse {

    @Schema(description = "User's UUID")
    private final UUID id;

    @Schema(description = "Email address")
    private final String email;

    @Schema(description = "First name")
    private final String firstName;

    @Schema(description = "Last name")
    private final String lastName;

    @Schema(description = "Full display name")
    private final String fullName;

    @Schema(description = "Avatar URL")
    private final String avatarUrl;

    @Schema(description = "Platform role")
    private final UserRole role;

    @Schema(description = "Authentication provider")
    private final AuthProvider provider;

    @Schema(description = "Account status")
    private final AccountStatus accountStatus;

    @Schema(description = "Whether email is verified")
    private final boolean emailVerified;

    @Schema(description = "Last login timestamp")
    private final Instant lastLoginAt;

    @Schema(description = "Account creation timestamp")
    private final Instant createdAt;
}
