package com.hiresignal.recruiter.domain;

import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Configuration for a job's hiring pipeline stages.
 */
@Entity
@Table(name = "hiring_pipelines")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HiringPipeline extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private JobPosting job;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_stages")
    private String customStages; // JSON array of stage names
}
