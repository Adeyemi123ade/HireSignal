package com.hiresignal.auth.dto;

import com.hiresignal.auth.domain.UserRole;
import com.hiresignal.common.validation.StrongPassword;
import com.hiresignal.common.validation.ValidName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

/**
 * Request DTO for new user registration.
 *
 * <p>Validates all fields before the service layer processes them.
 * Roles are explicitly provided to route the user to the correct journey:
 * candidates and recruiters have entirely separate onboarding flows.
 */
@Data
@Builder
@Schema(description = "User registration request")
public class RegisterRequest {

    @Schema(description = "First name", example = "James")
    @NotBlank(message = "First name is required")
    @ValidName
    @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
    private String firstName;

    @Schema(description = "Last name", example = "Okafor")
    @NotBlank(message = "Last name is required")
    @ValidName
    @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
    private String lastName;

    @Schema(description = "Email address", example = "james.okafor@email.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Schema(description = "Password — min 8 chars, must contain upper, lower, digit, special")
    @NotBlank(message = "Password is required")
    @StrongPassword
    private String password;

    @Schema(description = "Platform role — CANDIDATE or RECRUITER", example = "CANDIDATE")
    @NotNull(message = "Role is required")
    private UserRole role;
}
