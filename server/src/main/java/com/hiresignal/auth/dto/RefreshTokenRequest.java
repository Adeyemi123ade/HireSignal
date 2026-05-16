package com.hiresignal.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request DTO for JWT access token refresh.
 */
@Data
@Schema(description = "Token refresh request")
public class RefreshTokenRequest {

    @Schema(description = "The refresh token issued at login or previous refresh")
    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}
