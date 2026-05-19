package com.hiresignal.recruiter.dto;

import com.hiresignal.intelligence.domain.TrustLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Summary view for talent discovery results.
 */
@Value
@Builder
@Schema(description = "Candidate summary for talent explorer")
public class TalentSummaryResponse {
    UUID candidateId;
    String fullName;
    String headline;
    String avatarUrl;
    String country;
    
    TrustLevel trustLevel;
    BigDecimal trustScore;
    
    List<String> topCompetencies;
    boolean identityVerified;
    
    boolean savedByRecruiter;
}
