package com.hiresignal.assessment.repository;

import com.hiresignal.assessment.domain.VideoResponse;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for video responses.
 */
@Repository
public interface VideoResponseRepository extends SoftDeleteRepository<VideoResponse> {
    
    Optional<VideoResponse> findByResponseIdAndDeletedAtIsNull(UUID responseId);
    
    List<VideoResponse> findBySessionIdAndDeletedAtIsNull(UUID sessionId);
}
