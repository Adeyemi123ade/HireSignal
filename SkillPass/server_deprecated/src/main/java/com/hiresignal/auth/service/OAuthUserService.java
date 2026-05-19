package com.hiresignal.auth.service;

import com.hiresignal.auth.domain.*;
import com.hiresignal.auth.repository.UserRepository;
import com.hiresignal.common.exception.ConflictException;
import com.hiresignal.common.exception.ForbiddenException;
import com.hiresignal.common.util.StringUtil;
import com.hiresignal.security.oauth.OAuthUserInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for resolving and provisioning users from OAuth2 provider data.
 *
 * <p>Handles the user creation/update logic for OAuth flows:
 * <ul>
 *   <li>If a user with matching provider + providerId exists → return them</li>
 *   <li>If a user with matching email exists (local account) → link OAuth provider</li>
 *   <li>Otherwise → auto-register a new user from provider data</li>
 * </ul>
 *
 * <p>This "find-or-create" pattern means OAuth users don't need a separate
 * registration step after the first login.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OAuthUserService {

    private final UserRepository userRepository;

    /**
     * Finds an existing user or creates a new one from OAuth2 provider data.
     *
     * @param userInfo   normalized OAuth2 user information
     * @param provider   the OAuth2 provider
     * @param role       the requested role (required for new user registration)
     * @return the resolved {@link User} — either existing or newly created
     */
    @Transactional
    public User findOrCreate(OAuthUserInfo userInfo, AuthProvider provider, UserRole role) {
        String normalizedEmail = StringUtil.normalizeEmail(userInfo.getEmail());

        // 1) Look up by provider + providerId (returning user via same OAuth provider)
        Optional<User> byProvider = userRepository.findByProviderAndProviderId(
                provider.name(), userInfo.getProviderId()
        );
        if (byProvider.isPresent()) {
            User user = byProvider.get();
            updateOAuthProfile(user, userInfo);
            return userRepository.save(user);
        }

        // 2) Look up by email (user registered locally — link OAuth provider)
        Optional<User> byEmail = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (byEmail.isPresent()) {
            User user = byEmail.get();
            if (user.getProvider() == AuthProvider.LOCAL) {
                // Link the OAuth provider to the existing local account
                user.setProvider(provider);
                user.setProviderId(userInfo.getProviderId());
                updateOAuthProfile(user, userInfo);
                log.info("OAuth provider linked to existing account — userId={} provider={}", user.getId(), provider);
                return userRepository.save(user);
            } else {
                // Existing OAuth account with same email but different provider
                throw new ConflictException(
                        "An account with this email already exists via " + user.getProvider() +
                        ". Please log in with that provider."
                );
            }
        }

        // 3) New user — auto-register from OAuth provider data
        if (role == null) {
            throw new ForbiddenException("ROLE_REQUIRED",
                    "Please specify your role (CANDIDATE or RECRUITER) to complete your first login.");
        }

        if (role == UserRole.ADMIN) {
            throw new ForbiddenException("Admin accounts cannot be created via OAuth.");
        }

        User newUser = User.builder()
                .email(normalizedEmail)
                .firstName(userInfo.resolvedFirstName())
                .lastName(userInfo.resolvedLastName())
                .passwordHash(null) // OAuth users have no local password
                .role(role)
                .provider(provider)
                .providerId(userInfo.getProviderId())
                .avatarUrl(userInfo.getAvatarUrl())
                .emailVerified(userInfo.isEmailVerified())
                .accountStatus(userInfo.isEmailVerified() ? AccountStatus.ACTIVE : AccountStatus.PENDING_VERIFICATION)
                .build();

        userRepository.save(newUser);
        log.info("New user registered via OAuth — userId={} provider={} role={}", newUser.getId(), provider, role);
        return newUser;
    }

    /**
     * Updates mutable profile fields from the OAuth provider on each login.
     * Keeps avatar and name in sync with provider profile.
     */
    private void updateOAuthProfile(User user, OAuthUserInfo info) {
        // Only update avatar if user hasn't uploaded a custom one
        if (info.getAvatarUrl() != null && user.getAvatarPublicId() == null) {
            user.setAvatarUrl(info.getAvatarUrl());
        }
    }
}
