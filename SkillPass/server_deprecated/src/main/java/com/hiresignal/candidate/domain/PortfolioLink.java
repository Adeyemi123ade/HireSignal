package com.hiresignal.candidate.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * An external portfolio or project link attached to a {@link CandidateProfile}.
 *
 * <p>Candidates may add up to 20 portfolio links across different types:
 * personal projects, open-source contributions, publications, and awards.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "portfolio_links",
        indexes = {
                @Index(name = "idx_portfolio_links_candidate", columnList = "candidate_id"),
        }
)
public class PortfolioLink extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateProfile candidateProfile;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "url", nullable = false, columnDefinition = "TEXT")
    private String url;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Category of the portfolio item.
     * Values: PROJECT, PUBLICATION, AWARD, OPEN_SOURCE, OTHER.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "link_type", nullable = false, length = 30)
    @Builder.Default
    private PortfolioLinkType linkType = PortfolioLinkType.PROJECT;

    /** Relative ordering for display in profile. Lower = appears first. */
    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private int displayOrder = 0;
}
