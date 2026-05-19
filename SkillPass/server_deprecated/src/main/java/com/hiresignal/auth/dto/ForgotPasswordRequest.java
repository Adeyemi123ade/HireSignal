package com.hiresignal.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request DTO for initiating a password reset flow.
 */
@Data
@Schema(description = "Password reset request — sends reset email")
public class ForgotPasswordRequest {

    @Schema(description = "Email address of the account to reset", example = "james.okafor@email.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    private String email;
}
