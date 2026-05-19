package com.hiresignal.assessment.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

/**
 * Video response data for relevant questions.
 */
@Entity
@Table(name = "video_responses")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoResponse extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "response_id", nullable = false)
    private CandidateResponse response;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private AssessmentSession session;

    @Column(name = "video_url", columnDefinition = "TEXT")
    private String videoUrl;

    @Column(name = "video_public_id", columnDefinition = "TEXT")
    private String videoPublicId;

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "upload_status", nullable = false, length = 20)
    @Builder.Default
    private String uploadStatus = "PENDING";

    @Column(name = "retake_number", nullable = false)
    @Builder.Default
    private int retakeNumber = 1;

    @Column(name = "ai_transcript", columnDefinition = "TEXT")
    private String aiTranscript;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ai_evaluation")
    private String aiEvaluation;

    @Column(name = "ai_score", precision = 5, scale = 2)
    private BigDecimal aiScore;
}
