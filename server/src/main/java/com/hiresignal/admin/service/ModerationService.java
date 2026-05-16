package com.hiresignal.admin.service;

import com.hiresignal.admin.domain.ModerationCase;
import com.hiresignal.admin.domain.ModerationStatus;
import com.hiresignal.admin.dto.UserModerationRequest;
import com.hiresignal.admin.repository.ModerationCaseRepository;
import com.hiresignal.auth.domain.User;
import com.hiresignal.auth.repository.UserRepository;
import com.hiresignal.common.exception.HireSignalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for administrative moderation and user management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModerationService {

    private final UserRepository           userRepository;
    private final ModerationCaseRepository caseRepository;
    private final AuditService             auditService;

    @Transactional
    public void moderateUser(UUID adminId, UserModerationRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));

        if (request.isSuspend()) {
            user.setActive(false);
            auditService.logAction(adminId, user.getId(), "USER", "SUSPENSION", "Suspended user: " + request.getReason(), null);
        } else {
            user.setActive(true);
            auditService.logAction(adminId, user.getId(), "USER", "ACTIVATION", "Activated user", null);
        }

        userRepository.save(user);
    }

    @Transactional
    public void updateCaseStatus(UUID caseId, ModerationStatus status, String notes) {
        ModerationCase mCase = caseRepository.findById(caseId)
                .orElseThrow(() -> new HireSignalException(HttpStatus.NOT_FOUND, "CASE_NOT_FOUND", "Moderation case not found"));

        mCase.setStatus(status);
        mCase.setNotes(notes);
        caseRepository.save(mCase);
    }
}
