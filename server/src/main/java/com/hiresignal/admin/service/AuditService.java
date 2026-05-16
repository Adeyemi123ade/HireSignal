package com.hiresignal.admin.service;

import com.hiresignal.admin.domain.PlatformAuditLog;
import com.hiresignal.admin.repository.PlatformAuditLogRepository;
import com.hiresignal.auth.domain.User;
import com.hiresignal.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Service for global platform audit logging.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final PlatformAuditLogRepository auditRepository;
    private final UserRepository              userRepository;

    @Transactional
    public void logAction(UUID actorId, UUID targetId, String targetType, String action, String description, String metadata) {
        User actor = userRepository.findById(actorId).orElse(null);
        if (actor == null) return;

        PlatformAuditLog entry = PlatformAuditLog.builder()
                .actor(actor)
                .targetId(targetId)
                .targetType(targetType)
                .action(action)
                .description(description)
                .metadata(metadata)
                .createdAt(Instant.now())
                .build();

        auditRepository.save(entry);
        log.info("Audit: {} performed {} on {} {}", actor.getEmail(), action, targetType, targetId);
    }
}
