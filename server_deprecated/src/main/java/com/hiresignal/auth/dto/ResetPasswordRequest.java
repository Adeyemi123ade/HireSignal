package com.hiresignal.auth.dto;

import com.hiresignal.common.validation.StrongPassword;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request DTO for completing a password reset with a valid reset token.
 */
@Data
@Schema(description = "Reset password with token — completes the reset flow")
public class ResetPasswordRequest {

    @Schema(description = "Password reset token received via email")
    @NotBlank(message = "Reset token is required")
    private String token;

    @Schema(description = "New password — must meet complexity requirements")
    @NotBlank(message = "New password is required")
    @StrongPassword
    private String newPassword;

    @Schema(description = "Password confirmation — must match newPassword")
    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;
}
