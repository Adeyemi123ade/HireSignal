package com.hiresignal.auth.dto;

import com.hiresignal.common.validation.StrongPassword;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request DTO for changing the current user's password (authenticated endpoint).
 */
@Data
@Schema(description = "Change password — requires current password for verification")
public class ChangePasswordRequest {

    @Schema(description = "Current password for identity verification")
    @NotBlank(message = "Current password is required")
    private String currentPassword;

    @Schema(description = "New password — must meet complexity requirements")
    @NotBlank(message = "New password is required")
    @StrongPassword
    private String newPassword;

    @Schema(description = "New password confirmation")
    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;
}
