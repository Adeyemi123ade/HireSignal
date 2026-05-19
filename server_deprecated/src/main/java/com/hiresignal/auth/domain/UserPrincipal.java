package com.hiresignal.auth.domain;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Spring Security {@link UserDetails} adapter for the {@link User} entity.
 *
 * <p>Wraps the {@link User} entity without exposing it directly to the Security layer.
 * This keeps the domain entity clean of Spring Security concerns while satisfying
 * the {@link UserDetails} contract.
 *
 * <p>The {@code username} exposed to Spring Security is the user's {@code email}.
 * The {@code userId} provides the UUID for fast entity lookup after authentication.
 */
@Getter
public class UserPrincipal implements UserDetails {

    private final UUID userId;
    private final String email;
    private final String passwordHash;
    private final UserRole role;
    private final AccountStatus accountStatus;
    private final boolean emailVerified;
    private final boolean locked;

    private UserPrincipal(User user) {
        this.userId        = user.getId();
        this.email         = user.getEmail();
        this.passwordHash  = user.getPasswordHash();
        this.role          = user.getRole();
        this.accountStatus = user.getAccountStatus();
        this.emailVerified = user.isEmailVerified();
        this.locked        = user.isLocked();
    }

    /**
     * Factory method — the only way to create a {@link UserPrincipal}.
     */
    public static UserPrincipal of(User user) {
        return new UserPrincipal(user);
    }

    // ── UserDetails Contract ──────────────────────────────────────────────────

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.toSpringRole()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    /**
     * Returns the email as the Spring Security username.
     * JWTs carry the email as the {@code sub} claim.
     */
    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Account is non-expired for all active states.
     * Expiry is handled via {@link AccountStatus} checks in {@link AccountStatus#canAuthenticate()}.
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Account is locked if {@code lockedUntil} is in the future.
     */
    @Override
    public boolean isAccountNonLocked() {
        return !locked;
    }

    /**
     * Credentials never expire at the entity level — JWT expiry handles this.
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Account is enabled only when it is in {@link AccountStatus#ACTIVE} state.
     */
    @Override
    public boolean isEnabled() {
        return accountStatus == AccountStatus.ACTIVE;
    }

    /**
     * @return {@code true} if the email is verified but account may not yet be ACTIVE.
     */
    public boolean isPendingVerification() {
        return accountStatus == AccountStatus.PENDING_VERIFICATION;
    }
}
