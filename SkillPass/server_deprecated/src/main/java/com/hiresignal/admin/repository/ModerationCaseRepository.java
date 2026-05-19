package com.hiresignal.admin.repository;

import com.hiresignal.admin.domain.ModerationCase;
import com.hiresignal.admin.domain.ModerationStatus;
import com.hiresignal.common.entity.SoftDeleteRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ModerationCaseRepository extends SoftDeleteRepository<ModerationCase> {
    List<ModerationCase> findByStatusOrderByCreatedAtDesc(ModerationStatus status);
    List<ModerationCase> findByAssignedAdminId(UUID adminId);
}
