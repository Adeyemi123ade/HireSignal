package com.hiresignal.passport.dto;

import com.hiresignal.passport.domain.PassportVisibility;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

/**
 * Request to update passport settings.
 */
@Value
@Builder
public class PassportUpdateRequest {

    @Size(min = 3, max = 100)
    @Pattern(regexp = "^[a-z0-9-]+$", message = "Slug must be alphanumeric and hyphenated")
    String slug;

    PassportVisibility visibility;

    Boolean showCompetencies;
    Boolean showTrustScore;
    Boolean showCertificates;
    Boolean showPortfolio;
    Boolean showExperience;
    Boolean showContactInfo;
}
