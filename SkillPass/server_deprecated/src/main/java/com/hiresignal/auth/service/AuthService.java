package com.hiresignal.auth.service;

import com.hiresignal.auth.domain.*;
import com.hiresignal.auth.dto.*;
import com.hiresignal.auth.repository.RefreshTokenRepository;
import com.hiresignal.auth.repository.UserRepository;
import com.hiresignal.common.constant.AppConstants;
import com.hiresignal.common.constant.ErrorCodes;
import com.hiresignal.common.exception.*;
import com.hiresignal.common.util.SecurityUtil;
import com.hiresignal.common.util.StringUtil;
import com.hiresignal.infrastructure.redis.RedisService;
import com.hiresignal.security.config.HireSignalSecurityProperties;
import com.hiresignal.security.jwt.JwtService;
import com.hiresignal.security.jwt.JwtTokenStore;
import com.hiresignal.security.oauth.OAuthUserInfo;
import com.hiresignal.security.oauth.OAuthVerifierRegistry;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Core authentication service implementing all auth flows for HireSignal.
 *
 * <p><b>Supported flows:</b>
 * <ol>
 *   <li><b>Registration</b> — email/password, role selection, email verification token</li>
 *   <li><b>Login</b> — credential validation, lockout enforcement, JWT issuance</li>
 *   <li><b>Token Refresh</b> — one-time refresh token rotation with blacklist check</li>
 *   <li><b>Logout</b> — access token blacklist + refresh token revocation</li>
 *   <li><b>Email Verification</b> — token validation and account activation</li>
 *   <li><b>Password Reset</b> — forgot + reset with time-limited tokens</li>
 *   <li><b>Change Password</b> — authenticated password update</li>
 *   <li><b>OAuth2</b> — provider token verification and account linking</li>
 * </ol>
 *
 * <p>All write operations use {@code @Transactional} to guarantee atomicity.
 * All read operations use {@code @Transactional(readOnly = true)} for performance.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository           userRepository;
    private final RefreshTokenRepository   refreshTokenRepository;
    private final PasswordEncoder          passwordEncoder;
    private final AuthenticationManager    authenticationManager;
    private final JwtService               jwtService;
    private final JwtTokenStore            jwtTokenStore;
    private final RedisService             redisService;
    private final HireSignalSecurityProperties securityProperties;
    private final OAuthVerifierRegistry    oAuthVerifierRegistry;
    private final OAuthUserService         oAuthUserService;

    // ═════════════════════════════════════════════════════════════════════════
    //  Registration
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Registers a new user with email/password credentials.
     *
     * <p>Steps:
     * <ol>
     *   <li>Validate that the email is not already registered</li>
     *   <li>Hash the password with BCrypt</li>
     *   <li>Persist the new {@link User} in {@code PENDING_VERIFICATION} state</li>
     *   <li>Generate and store an email verification token in Redis</li>
     *   <li>Return registration confirmation (no JWT — email must be verified first)</li>
     * </ol>
     *
     * @param request registration request DTO
     * @return {@link AuthResponse} — no tokens issued until email is verified
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = StringUtil.normalizeEmail(request.getEmail());

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException(ErrorCodes.EMAIL_ALREADY_REGISTERED,
                    "An account with this email already exists.");
        }

        // Enforce only CANDIDATE or RECRUITER roles during self-registration
        if (request.getRole() == UserRole.ADMIN) {
            throw new ForbiddenException(ErrorCodes.FORBIDDEN, "Admin accounts cannot be self-registered.");
        }

        String emailVerificationToken = SecurityUtil.generateToken(32);
        Instant tokenExpiry = Instant.now().plusSeconds(AppConstants.EMAIL_TOKEN_TTL_SECONDS);

        User user = User.builder()
                .email(normalizedEmail)
                .firstName(request.getFirstName().strip())
                .lastName(request.getLastName().strip())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .provider(AuthProvider.LOCAL)
                .accountStatus(AccountStatus.PENDING_VERIFICATION)
                .emailVerified(false)
                .emailToken(emailVerificationToken)
                .emailTokenExpiry(tokenExpiry)
                .build();

        userRepository.save(user);

        // Store verification token in Redis (fast lookup, auto-expiry)
        redisService.set(
                AppConstants.REDIS_EMAIL_TOKEN_PREFIX + emailVerificationToken,
                user.getId().toString(),
                Duration.ofSeconds(AppConstants.EMAIL_TOKEN_TTL_SECONDS)
        );

        log.info("User registered — id={} email={} role={}",
                user.getId(), StringUtil.maskMiddle(normalizedEmail, 3, 4), user.getRole());

        // Return user info only — tokens are issued after email verification
        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .emailVerified(false)
                .isNewUser(true)
                .build();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Login
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Authenticates a user with email and password, issuing JWT tokens on success.
     *
     * <p>Security checks:
     * <ul>
     *   <li>Account lockout (after 5 failed attempts)</li>
     *   <li>Email verification gate</li>
     *   <li>Account status gate (ACTIVE required)</li>
     *   <li>BCrypt password verification via Spring Security</li>
     * </ul>
     *
     * @param request   login DTO
     * @param httpRequest  for IP extraction and lockout tracking
     * @return {@link AuthResponse} with access + refresh tokens
     */
    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        String normalizedEmail = StringUtil.normalizeEmail(request.getEmail());
        String clientIp = resolveClientIp(httpRequest);

        // Load user — fail with vague message (prevent email enumeration)
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException(ErrorCodes.INVALID_CREDENTIALS, "Invalid email or password."));

        // Lockout check
        if (user.isLocked()) {
            throw new UnauthorizedException(ErrorCodes.ACCOUNT_LOCKED,
                    "Your account is temporarily locked due to multiple failed attempts. Please try again later.");
        }

        // Email verification gate
        if (!user.isEmailVerified()) {
            throw new UnauthorizedException(ErrorCodes.EMAIL_NOT_VERIFIED,
                    "Please verify your email address before logging in.");
        }

        // Account status gate
        if (!user.getAccountStatus().canAuthenticate()) {
            String message = switch (user.getAccountStatus()) {
                case SUSPENDED   -> "Your account has been suspended. Please contact support.";
                case BANNED      -> "Your account has been permanently banned.";
                case DEACTIVATED -> "Your account has been deactivated.";
                default          -> "Your account is not active.";
            };
            throw new UnauthorizedException(ErrorCodes.ACCOUNT_RESTRICTED, message);
        }

        // Authenticate via Spring Security (BCrypt verification)
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
            );
            UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
            user.recordSuccessfulLogin(clientIp);
            userRepository.save(user);

            log.info("User logged in — id={} role={}", user.getId(), user.getRole());
            return buildAuthResponse(user, false);

        } catch (BadCredentialsException ex) {
            user.recordFailedLogin();
            userRepository.save(user);
            log.warn("Failed login attempt — email={} attempts={}", StringUtil.maskMiddle(normalizedEmail, 3, 4), user.getFailedLoginAttempts());
            throw new UnauthorizedException(ErrorCodes.INVALID_CREDENTIALS, "Invalid email or password.");
        } catch (DisabledException ex) {
            throw new UnauthorizedException(ErrorCodes.ACCOUNT_DISABLED, "Your account is disabled.");
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Token Refresh
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Rotates the refresh token and issues a new access token.
     *
     * <p>One-time use: the presented refresh token is revoked immediately and
     * a fresh pair is issued. This limits the impact of token theft.
     *
     * @param request the refresh token request DTO
     * @return new {@link AuthResponse} with rotated tokens
     */
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String rawToken = request.getRefreshToken();

        RefreshToken refreshToken = refreshTokenRepository.findValidToken(rawToken, Instant.now())
                .orElseThrow(() -> new UnauthorizedException(ErrorCodes.INVALID_TOKEN,
                        "Invalid or expired refresh token. Please log in again."));

        User user = refreshToken.getUser();

        // Revoke the consumed token (rotation)
        refreshToken.revoke();
        refreshTokenRepository.save(refreshToken);

        log.debug("Refresh token rotated — userId={}", user.getId());
        return buildAuthResponse(user, false);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Logout
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Logs out the current user by revoking both access and refresh tokens.
     *
     * @param accessToken  the current access token (to blacklist in Redis)
     * @param userId       the authenticated user's ID
     */
    @Transactional
    public void logout(String accessToken, UUID userId) {
        // Blacklist the access token in Redis (prevents reuse until expiry)
        jwtTokenStore.revokeToken(accessToken);

        // Revoke all active refresh tokens for this user
        int revoked = refreshTokenRepository.revokeAllByUserId(userId, Instant.now());

        log.info("User logged out — userId={} refreshTokensRevoked={}", userId, revoked);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Email Verification
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Verifies a user's email address using the token sent during registration.
     *
     * @param token the verification token from the email link
     * @return {@link AuthResponse} with full JWT tokens — user is now active
     */
    @Transactional
    public AuthResponse verifyEmail(String token) {
        // Try Redis first (fast path), fall back to DB
        String userIdFromCache = redisService.get(
                AppConstants.REDIS_EMAIL_TOKEN_PREFIX + token, String.class
        ).orElse(null);

        User user;
        if (userIdFromCache != null) {
            UUID userId = UUID.fromString(userIdFromCache);
            user = userRepository.findActiveById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        } else {
            user = userRepository.findByEmailToken(token)
                    .orElseThrow(() -> new UnauthorizedException(ErrorCodes.INVALID_EMAIL_TOKEN,
                            "Invalid or expired email verification link."));
        }

        // Check token validity
        if (user.getEmailTokenExpiry() != null && Instant.now().isAfter(user.getEmailTokenExpiry())) {
            throw new UnauthorizedException(ErrorCodes.EMAIL_TOKEN_EXPIRED,
                    "Email verification link has expired. Please request a new one.");
        }

        if (user.isEmailVerified()) {
            throw new ConflictException("Your email is already verified.");
        }

        // Activate the account
        user.activate();
        userRepository.save(user);

        // Clean up Redis entry
        redisService.delete(AppConstants.REDIS_EMAIL_TOKEN_PREFIX + token);

        log.info("Email verified — userId={}", user.getId());
        return buildAuthResponse(user, true);
    }

    /**
     * Resends the email verification token for a pending account.
     *
     * @param email the registered email address
     */
    @Transactional
    public void resendVerificationEmail(String email) {
        String normalizedEmail = StringUtil.normalizeEmail(email);

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", normalizedEmail));

        if (user.isEmailVerified()) {
            throw new ConflictException("Email is already verified.");
        }

        String newToken = SecurityUtil.generateToken(32);
        Instant expiry  = Instant.now().plusSeconds(AppConstants.EMAIL_TOKEN_TTL_SECONDS);

        user.setEmailToken(newToken);
        user.setEmailTokenExpiry(expiry);
        userRepository.save(user);

        redisService.set(
                AppConstants.REDIS_EMAIL_TOKEN_PREFIX + newToken,
                user.getId().toString(),
                Duration.ofSeconds(AppConstants.EMAIL_TOKEN_TTL_SECONDS)
        );

        log.info("Verification email resent — userId={}", user.getId());
        // TODO: Batch 5 — trigger email dispatch via EmailService
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Password Reset
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Initiates a password reset by generating a time-limited reset token.
     *
     * <p>Always returns success — never reveals whether an email is registered
     * (prevents account enumeration attacks).
     *
     * @param request contains the email address
     */
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = StringUtil.normalizeEmail(request.getEmail());

        userRepository.findByEmailIgnoreCase(normalizedEmail).ifPresent(user -> {
            String resetToken = SecurityUtil.generateToken(32);
            Instant expiry    = Instant.now().plusSeconds(AppConstants.PASSWORD_RESET_TTL_SECONDS);

            user.setPasswordResetToken(resetToken);
            user.setPasswordResetExpiry(expiry);
            userRepository.save(user);

            redisService.set(
                    AppConstants.REDIS_RESET_TOKEN_PREFIX + resetToken,
                    user.getId().toString(),
                    Duration.ofSeconds(AppConstants.PASSWORD_RESET_TTL_SECONDS)
            );

            log.info("Password reset initiated — userId={}", user.getId());
            // TODO: Batch 5 — trigger reset email via EmailService
        });
        // Silently succeed even if email not found
    }

    /**
     * Completes the password reset flow using the token from the reset email.
     *
     * @param request contains the reset token and new password
     */
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessRuleException(ErrorCodes.VALIDATION_FAILED,
                    "Password and confirmation do not match.");
        }

        User user = userRepository.findByPasswordResetToken(request.getToken())
                .orElseThrow(() -> new UnauthorizedException(ErrorCodes.INVALID_RESET_TOKEN,
                        "Invalid or expired password reset link."));

        if (user.getPasswordResetExpiry() != null && Instant.now().isAfter(user.getPasswordResetExpiry())) {
            throw new UnauthorizedException(ErrorCodes.RESET_TOKEN_EXPIRED,
                    "Password reset link has expired. Please request a new one.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetToken(null);
        user.setPasswordResetExpiry(null);
        userRepository.save(user);

        // Revoke all refresh tokens — forces re-login on all devices
        refreshTokenRepository.revokeAllByUserId(user.getId(), Instant.now());
        redisService.delete(AppConstants.REDIS_RESET_TOKEN_PREFIX + request.getToken());

        log.info("Password reset completed — userId={}", user.getId());
    }

    /**
     * Changes the password for an authenticated user, verifying the current password first.
     *
     * @param request    contains currentPassword, newPassword, confirmPassword
     * @param userId     the authenticated user's ID
     */
    @Transactional
    public void changePassword(ChangePasswordRequest request, UUID userId) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessRuleException(ErrorCodes.VALIDATION_FAILED,
                    "New password and confirmation do not match.");
        }

        User user = userRepository.findActiveById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException(ErrorCodes.INVALID_CREDENTIALS, "Current password is incorrect.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Revoke all refresh tokens — security best practice after password change
        refreshTokenRepository.revokeAllByUserId(userId, Instant.now());

        log.info("Password changed — userId={}", userId);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Current User
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Returns the profile of the currently authenticated user.
     *
     * @param userId the authenticated user's UUID
     * @return {@link UserResponse} with profile data
     */
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(UUID userId) {
        User user = userRepository.findActiveById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return mapToUserResponse(user);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  OAuth2 — Provider Token Verification
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Authenticates or registers a user via OAuth2 provider token.
     *
     * <p>The frontend sends the provider access token after completing the OAuth2
     * authorization code flow. This method:
     * <ol>
     *   <li>Verifies the token with the provider's userinfo endpoint</li>
     *   <li>Finds or creates the HireSignal user</li>
     *   <li>Issues HireSignal JWT tokens</li>
     * </ol>
     *
     * <p><b>Note:</b> Full provider-specific verification implementations are added
     * in the {@link com.hiresignal.security.oauth} package. This method delegates
     * to those handlers.
     *
     * @param request OAuth2 request DTO
     * @return {@link AuthResponse} with HireSignal JWT tokens
     */
    @Transactional
    public AuthResponse authenticateOAuth(OAuthRequest request, HttpServletRequest httpRequest) {
        // 1) Verify the provider token and get normalized user info
        OAuthUserInfo userInfo = oAuthVerifierRegistry.verify(request.getProvider(), request.getProviderToken());

        // 2) Find or create user from provider data
        User user = oAuthUserService.findOrCreate(userInfo, request.getProvider(), request.getRole());

        // 3) Record login metadata
        String clientIp = resolveClientIp(httpRequest);
        user.recordSuccessfulLogin(clientIp);
        userRepository.save(user);

        boolean isNewUser = user.getLastLoginAt() == null
                || user.getLastLoginAt().isAfter(Instant.now().minusSeconds(5));

        log.info("OAuth login — userId={} provider={} role={}", user.getId(), request.getProvider(), user.getRole());
        return buildAuthResponse(user, isNewUser);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Internal Helpers
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Builds a complete {@link AuthResponse} including access + refresh JWT tokens.
     */
    private AuthResponse buildAuthResponse(User user, boolean isNewUser) {
        UserPrincipal principal = UserPrincipal.of(user);

        // Generate access token with embedded role and userId claims
        String accessToken = jwtTokenStore.generateAccessTokenWithClaims(
                principal, user.getId().toString(), principal.getAuthorities()
        );

        // Create persisted refresh token
        String rawRefreshToken = SecurityUtil.generateToken(48);
        long refreshExpiryMs   = securityProperties.getJwt().getRefreshTokenExpiryMs();

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(rawRefreshToken)
                .expiresAt(Instant.now().plusMillis(refreshExpiryMs))
                .build();
        refreshTokenRepository.save(refreshToken);

        long accessExpiryMs = securityProperties.getJwt().getAccessTokenExpiryMs();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefreshToken)
                .accessTokenExpiresIn(accessExpiryMs)
                .tokenType("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole())
                .emailVerified(user.isEmailVerified())
                .isNewUser(isNewUser)
                .build();
    }

    /** Maps a {@link User} entity to a {@link UserResponse} DTO. */
    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole())
                .provider(user.getProvider())
                .accountStatus(user.getAccountStatus())
                .emailVerified(user.isEmailVerified())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .build();
    }

    /** Extracts the real client IP respecting reverse proxy headers. */
    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
