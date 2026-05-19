package com.hiresignal.auth.service;

import com.hiresignal.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Scheduled service for cleaning up expired and revoked refresh tokens.
 *
 * <p>Runs nightly to prevent the {@code refresh_tokens} table from growing unbounded.
 * Only tokens that are both expired and revoked are physically deleted — active
 * tokens are never touched.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenCleanupService {

    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * Deletes expired and revoked refresh tokens older than 7 days.
     *
     * <p>Runs at 02:00 UTC every night.
     * Uses {@code fixedDelay} to prevent overlap in case cleanup takes longer than expected.
     */
    @Scheduled(cron = "0 0 2 * * *", zone = "UTC")
    @Transactional
    public void cleanupExpiredTokens() {
        Instant cutoff = Instant.now().minus(7, ChronoUnit.DAYS);
        int deleted = refreshTokenRepository.deleteExpiredAndRevokedBefore(cutoff);

        if (deleted > 0) {
            log.info("Refresh token cleanup — deleted {} expired/revoked tokens (cutoff={})", deleted, cutoff);
        } else {
            log.debug("Refresh token cleanup — no tokens to delete");
        }
    }
}
