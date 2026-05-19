package com.hiresignal.assessment.repository;

import com.hiresignal.assessment.domain.SessionIntegrityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for integrity violation events.
 */
@Repository
public interface SessionIntegrityEventRepository extends JpaRepository<SessionIntegrityEvent, UUID> {
    
    List<SessionIntegrityEvent> findBySessionIdOrderByOccurredAtDesc(UUID sessionId);
    
    long countBySessionId(UUID sessionId);
}
