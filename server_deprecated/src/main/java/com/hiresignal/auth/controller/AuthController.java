package com.hiresignal.auth.controller;

import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.auth.dto.*;
import com.hiresignal.auth.service.AuthService;
import com.hiresignal.common.exception.UnauthorizedException;
import com.hiresignal.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication REST controller exposing all auth endpoints.
 *
 * <p>Base path: {@code /auth} — mapped under {@code /v1/auth} via WebMvcConfig prefix.
 *
 * <p>All endpoints return {@link ApiResponse} wrappers for consistent structure.
 * Token data is returned in the response body — the frontend is responsible for
 * storing tokens securely (HttpOnly cookies or secure storage).
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Registration, login, token management, and password operations")
public class AuthController {

    private final AuthService authService;

    // ── Registration ──────────────────────────────────────────────────────────

    @Operation(summary = "Register new user",
               description = "Creates a new account and sends an email verification link. No tokens are issued until the email is verified.")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(
                        response,
                        "Registration successful! Please check your email to verify your account."
                ));
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    @Operation(summary = "Login with email and password",
               description = "Authenticates credentials and returns JWT access and refresh tokens.")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        AuthResponse response = authService.login(request, httpRequest);

        return ResponseEntity.ok(ApiResponse.ok(response, "Login successful."));
    }

    // ── OAuth2 ────────────────────────────────────────────────────────────────

    @Operation(summary = "OAuth2 authentication",
               description = "Authenticates or registers via Google, LinkedIn, or GitHub. " +
                             "Submit the provider's access/ID token received after completing the OAuth2 flow.")
    @PostMapping("/oauth")
    public ResponseEntity<ApiResponse<AuthResponse>> oauthLogin(
            @Valid @RequestBody OAuthRequest request,
            HttpServletRequest httpRequest) {

        AuthResponse response = authService.authenticateOAuth(request, httpRequest);

        return ResponseEntity.ok(ApiResponse.ok(response, "OAuth authentication successful."));
    }

    // ── Token Refresh ─────────────────────────────────────────────────────────

    @Operation(summary = "Refresh access token",
               description = "Exchanges a valid refresh token for a new access token and rotated refresh token.")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthResponse response = authService.refreshToken(request);

        return ResponseEntity.ok(ApiResponse.ok(response, "Token refreshed successfully."));
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    @Operation(summary = "Logout current session",
               description = "Revokes the access token and all refresh tokens for the current user.",
               security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest request) {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("No active session to log out.");
        }

        String accessToken = authHeader.substring("Bearer ".length());
        authService.logout(accessToken, principal.getUserId());

        return ResponseEntity.ok(ApiResponse.ok(null, "Logged out successfully."));
    }

    // ── Current User ──────────────────────────────────────────────────────────

    @Operation(summary = "Get current user profile",
               description = "Returns the authenticated user's profile information.",
               security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @AuthenticationPrincipal UserPrincipal principal) {

        UserResponse response = authService.getCurrentUser(principal.getUserId());

        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // ── Email Verification ────────────────────────────────────────────────────

    @Operation(summary = "Verify email address",
               description = "Activates the account using the token from the verification email. Returns JWT tokens on success.")
    @GetMapping("/verify-email")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyEmail(
            @RequestParam("token") String token) {

        AuthResponse response = authService.verifyEmail(token);

        return ResponseEntity.ok(ApiResponse.ok(response, "Email verified successfully! Welcome to HireSignal."));
    }

    @Operation(summary = "Resend verification email",
               description = "Resends the email verification link for a pending account.")
    @PostMapping("/resend-verification")
    public ResponseEntity<ApiResponse<Void>> resendVerification(
            @RequestParam("email") String email) {

        authService.resendVerificationEmail(email);

        return ResponseEntity.ok(ApiResponse.ok(null,
                "If an unverified account exists for this email, a new verification link has been sent."));
    }

    // ── Password Reset ────────────────────────────────────────────────────────

    @Operation(summary = "Request password reset",
               description = "Sends a password reset email if the address is registered. " +
                             "Always returns success to prevent email enumeration.")
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        authService.forgotPassword(request);

        return ResponseEntity.ok(ApiResponse.ok(null,
                "If this email is registered, you will receive a password reset link shortly."));
    }

    @Operation(summary = "Reset password",
               description = "Completes the password reset using the token from the reset email.")
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        authService.resetPassword(request);

        return ResponseEntity.ok(ApiResponse.ok(null,
                "Password reset successfully. Please log in with your new password."));
    }

    // ── Change Password (Authenticated) ──────────────────────────────────────

    @Operation(summary = "Change password",
               description = "Changes the password for the authenticated user. Revokes all existing refresh tokens.",
               security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        authService.changePassword(request, principal.getUserId());

        return ResponseEntity.ok(ApiResponse.ok(null,
                "Password changed successfully. Please log in again on all devices."));
    }
}
