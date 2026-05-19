package com.hiresignal.admin.service;

import com.hiresignal.admin.domain.FraudSignal;
import com.hiresignal.admin.repository.FraudSignalRepository;
import com.hiresignal.auth.domain.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for fraud signal tracking and risk monitoring.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FraudMonitoringService {

    private final FraudSignalRepository fraudSignalRepository;

    @Transactional
    public void trackSignal(User user, UUID sessionId, String type, String evidence) {
        FraudSignal signal = FraudSignal.builder()
                .user(user)
                .sessionId(sessionId)
                .signalType(type)
                .evidence(evidence)
                .resolved(false)
                .build();
        
        fraudSignalRepository.save(signal);
        log.warn("Fraud Signal Detected: {} for user {}", type, user.getId());
    }
}
