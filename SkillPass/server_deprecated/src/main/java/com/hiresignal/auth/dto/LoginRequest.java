package com.hiresignal.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request DTO for email/password login.
 */
@Data
@Schema(description = "Login request with email and password")
public class LoginRequest {

    @Schema(description = "Registered email address", example = "james.okafor@email.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    private String email;

    @Schema(description = "Account password")
    @NotBlank(message = "Password is required")
    private String password;
}
