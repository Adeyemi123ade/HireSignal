package com.hiresignal.admin.dto;

import com.hiresignal.admin.domain.ModerationStatus;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

/**
 * Request to perform moderation on a user.
 */
@Value
@Builder
public class UserModerationRequest {
    UUID userId;
    boolean suspend;
    String reason;
}
