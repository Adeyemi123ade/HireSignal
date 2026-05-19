package com.hiresignal.recruiter.dto;

import com.hiresignal.intelligence.domain.CompetencyLevel;
import com.hiresignal.intelligence.domain.TrustLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

/**
 * Filter criteria for talent discovery.
 */
@Value
@Builder
@Schema(description = "Talent discovery search and filter criteria")
public class TalentSearchRequest {
    String query; // Search headline/bio/skills
    
    List<String> domains;
    CompetencyLevel minCompetencyLevel;
    BigDecimal minCompetencyScore;
    
    TrustLevel minTrustLevel;
    BigDecimal minTrustScore;
    
    List<String> countries;
    boolean onlyIdentityVerified;
    
    // Pagination & Sorting
    @Builder.Default
    int page = 0;
    @Builder.Default
    int size = 20;
    @Builder.Default
    String sortBy = "trustScore";
    @Builder.Default
    String sortDir = "DESC";
}
