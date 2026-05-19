package com.hiresignal.admin.repository;

import com.hiresignal.admin.domain.PlatformAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PlatformAuditLogRepository extends JpaRepository<PlatformAuditLog, UUID> {
    List<PlatformAuditLog> findByActorIdOrderByCreatedAtDesc(UUID actorId);
    List<PlatformAuditLog> findByTargetIdOrderByCreatedAtDesc(UUID targetId);
}
