package com.hiresignal.recruiter.dto;

import com.hiresignal.intelligence.dto.IntelligenceResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.util.List;

/**
 * Side-by-side comparison of candidates.
 */
@Value
@Builder
@Schema(description = "Side-by-side candidate comparison")
public class CandidateComparisonResponse {
    List<IntelligenceResponse.Profile> candidates;
}
