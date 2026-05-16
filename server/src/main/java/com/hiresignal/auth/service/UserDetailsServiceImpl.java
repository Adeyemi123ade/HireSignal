package com.hiresignal.auth.service;

import com.hiresignal.auth.domain.User;
import com.hiresignal.auth.domain.UserPrincipal;
import com.hiresignal.auth.repository.UserRepository;
import com.hiresignal.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Security {@link UserDetailsService} implementation.
 *
 * <p>Loads a {@link UserPrincipal} from the database by email address.
 * Called by the Spring Security authentication framework during:
 * <ul>
 *   <li>Email/password login (via {@link org.springframework.security.authentication.dao.DaoAuthenticationProvider})</li>
 *   <li>JWT filter validation (on every authenticated request)</li>
 * </ul>
 *
 * <p>Uses {@code @Transactional(readOnly = true)} for efficient read-only access.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Loads user details by email address.
     *
     * @param email the user's email address (used as Spring Security username)
     * @return {@link UserPrincipal} wrapping the found {@link User}
     * @throws UsernameNotFoundException if no active user with this email exists
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> {
                    log.debug("UserDetailsService: user not found for email={}", email);
                    // Intentionally vague message — don't reveal whether email exists
                    return new UsernameNotFoundException("User not found");
                });

        log.debug("UserDetailsService: loaded user id={} role={} status={}",
                user.getId(), user.getRole(), user.getAccountStatus());

        return UserPrincipal.of(user);
    }
}
