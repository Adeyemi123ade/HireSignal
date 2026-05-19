package com.hiresignal.recruiter.domain;

import com.hiresignal.assessment.domain.Assessment;
import com.hiresignal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * A job posting created by a recruiter.
 */
@Entity
@Table(name = "job_postings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobPosting extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recruiter_id", nullable = false)
    private RecruiterProfile recruiter;

    @Column(nullable = false, length = 250)
    private String title;

    @Column(nullable = false, unique = true, length = 300)
    private String slug;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    @Column(columnDefinition = "TEXT")
    private String benefits;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private JobStatus status = JobStatus.DRAFT;

    @Column(name = "job_type", nullable = false, length = 30)
    private String jobType; // FULL_TIME, CONTRACT, etc.

    @Column(name = "remote_policy", nullable = false, length = 30)
    private String remotePolicy; // ON_SITE, HYBRID, REMOTE

    @Column(length = 200)
    private String location;

    @Column(name = "primary_domain", length = 100)
    private String primaryDomain;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "required_skills")
    private String requiredSkills; // JSON list

    @Column(name = "salary_min")
    private Integer salaryMin;

    @Column(name = "salary_max")
    private Integer salaryMax;

    @Column(name = "salary_currency", length = 10)
    @Builder.Default
    private String salaryCurrency = "USD";

    @Column(name = "show_salary", nullable = false)
    private boolean showSalary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "required_assessment_id")
    private Assessment requiredAssessment;

    @Column(name = "view_count", nullable = false)
    private int viewCount;

    @Column(name = "application_count", nullable = false)
    private int applicationCount;

    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<JobApplication> applications = new ArrayList<>();
}
