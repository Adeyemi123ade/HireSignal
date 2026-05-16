package com.hiresignal.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

/**
 * Platform-wide analytics for administrators.
 */
@Value
@Builder
@Schema(description = "High-level platform analytics for admins")
public class AdminDashboardStats {
    long totalUsers;
    long totalCandidates;
    long totalRecruiters;
    
    long activeAssessments;
    long completedAssessments;
    
    BigDecimal averageTrustScore;
    long openModerationCases;
    long criticalFraudSignals;
    
    List<RegistrationTrend> registrations;
    List<SystemHealthMetric> health;
}

@Value
@Builder
class RegistrationTrend {
    String date;
    long count;
}

@Value
@Builder
class SystemHealthMetric {
    String component;
    String status;
    Double latencyMs;
}
