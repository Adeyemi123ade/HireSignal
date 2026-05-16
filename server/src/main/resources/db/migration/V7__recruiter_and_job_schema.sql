-- =============================================================================
--  V7 — Recruiter System & Job Management Schema
--  HireSignal — Batch 8: Recruiter Module
-- =============================================================================

-- ── Enums ────────────────────────────────────────────────────────────────────

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'job_status_enum') THEN
        CREATE TYPE job_status_enum AS ENUM (
            'DRAFT',
            'OPEN',
            'CLOSED',
            'ARCHIVED'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'application_status_enum') THEN
        CREATE TYPE application_status_enum AS ENUM (
            'PENDING',
            'REVIEWING',
            'ASSESSING',
            'INTERVIEWING',
            'OFFERED',
            'HIRED',
            'REJECTED',
            'WITHDRAWN'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'company_verification_status_enum') THEN
        CREATE TYPE company_verification_status_enum AS ENUM (
            'PENDING',
            'IN_PROGRESS',
            'VERIFIED',
            'REJECTED'
        );
    END IF;
END $$;

-- ── Recruiter Profiles Table ──────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS recruiter_profiles (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    user_id                 UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    -- Company Details
    company_name            VARCHAR(200) NOT NULL,
    company_website         TEXT,
    company_logo_url        TEXT,
    company_description     TEXT,
    company_size            VARCHAR(50),    -- e.g., "11-50", "501-1000"
    industry                VARCHAR(100),

    -- Recruiter Details
    job_title               VARCHAR(150),
    department              VARCHAR(100),
    is_admin_for_company    BOOLEAN     NOT NULL DEFAULT FALSE,

    -- Verification Status
    verification_status     VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    verified_at             TIMESTAMPTZ,

    -- Audit (BaseEntity)
    version                 BIGINT      NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by              VARCHAR(100),
    updated_by              VARCHAR(100),
    deleted_at              TIMESTAMPTZ,

    CONSTRAINT pk_recruiter_profiles PRIMARY KEY (id),
    CONSTRAINT uq_recruiter_user UNIQUE (user_id),
    CONSTRAINT chk_recruiter_verification CHECK (verification_status IN ('PENDING', 'IN_PROGRESS', 'VERIFIED', 'REJECTED'))
);

CREATE INDEX IF NOT EXISTS idx_recruiter_user ON recruiter_profiles (user_id);
CREATE INDEX IF NOT EXISTS idx_recruiter_company ON recruiter_profiles (company_name);

-- ── Job Postings Table ────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS job_postings (
    id                      UUID        NOT NULL DEFAULT gen_random_uuid(),
    recruiter_id            UUID        NOT NULL REFERENCES recruiter_profiles(id) ON DELETE CASCADE,

    -- Identity & Content
    title                   VARCHAR(250) NOT NULL,
    slug                    VARCHAR(300) NOT NULL,
    description             TEXT        NOT NULL,
    requirements            TEXT,
    benefits                TEXT,

    -- Classification
    status                  VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    job_type                VARCHAR(30) NOT NULL,   -- FULL_TIME, CONTRACT, INTERNSHIP, etc.
    remote_policy           VARCHAR(30) NOT NULL,   -- ON_SITE, HYBRID, REMOTE
    location                VARCHAR(200),           -- City, Country or "Global"

    -- Domain & Skills
    primary_domain          VARCHAR(100),           -- e.g., "Software Engineering"
    required_skills         JSONB,                  -- List of skill IDs or names

    -- Compensation
    salary_min              INTEGER,
    salary_max              INTEGER,
    salary_currency         VARCHAR(10) DEFAULT 'USD',
    show_salary             BOOLEAN     NOT NULL DEFAULT FALSE,

    -- Assessment Link (Optional)
    required_assessment_id  UUID        REFERENCES assessments(id) ON DELETE SET NULL,

    -- Analytics
    view_count              INTEGER     NOT NULL DEFAULT 0,
    application_count       INTEGER     NOT NULL DEFAULT 0,

    -- Audit (BaseEntity)
    version                 BIGINT      NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by              VARCHAR(100),
    updated_by              VARCHAR(100),
    deleted_at              TIMESTAMPTZ,

    CONSTRAINT pk_job_postings PRIMARY KEY (id),
    CONSTRAINT uq_job_slug UNIQUE (slug),
    CONSTRAINT chk_job_status CHECK (status IN ('DRAFT', 'OPEN', 'CLOSED', 'ARCHIVED'))
);

CREATE INDEX IF NOT EXISTS idx_jobs_recruiter   ON job_postings (recruiter_id);
CREATE INDEX IF NOT EXISTS idx_jobs_status      ON job_postings (status) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_jobs_domain      ON job_postings (primary_domain);
CREATE INDEX IF NOT EXISTS idx_jobs_slug        ON job_postings (slug);
CREATE INDEX IF NOT EXISTS idx_jobs_fts         ON job_postings
    USING GIN (to_tsvector('english', title || ' ' || description)) WHERE deleted_at IS NULL;

-- ── Job Applications Table ────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS job_applications (
    id                      UUID        NOT NULL DEFAULT gen_random_uuid(),
    job_id                  UUID        NOT NULL REFERENCES job_postings(id) ON DELETE CASCADE,
    candidate_id            UUID        NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,

    status                  VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    resume_url              TEXT,                   -- Snapshot of resume at time of application
    cover_letter            TEXT,

    -- Screening Process
    assessment_session_id   UUID        REFERENCES assessment_sessions(id) ON DELETE SET NULL,
    assessment_score        NUMERIC(5, 2),

    -- Recruiter Notes
    recruiter_notes         TEXT,
    internal_rating         SMALLINT,               -- 1-5 stars

    -- Audit (BaseEntity)
    version                 BIGINT      NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by              VARCHAR(100),
    updated_by              VARCHAR(100),
    deleted_at              TIMESTAMPTZ,

    CONSTRAINT pk_job_applications PRIMARY KEY (id),
    CONSTRAINT uq_job_candidate_app UNIQUE (job_id, candidate_id),
    CONSTRAINT chk_app_status CHECK (status IN (
        'PENDING', 'REVIEWING', 'ASSESSING', 'INTERVIEWING', 'OFFERED', 'HIRED', 'REJECTED', 'WITHDRAWN'
    ))
);

CREATE INDEX IF NOT EXISTS idx_apps_job         ON job_applications (job_id);
CREATE INDEX IF NOT EXISTS idx_apps_candidate   ON job_applications (candidate_id);
CREATE INDEX IF NOT EXISTS idx_apps_status      ON job_applications (status);

-- ── Saved Candidates Table ────────────────────────────────────────────────────
-- Recruiters bookmarking candidates for later.

CREATE TABLE IF NOT EXISTS saved_candidates (
    id                      UUID        NOT NULL DEFAULT gen_random_uuid(),
    recruiter_id            UUID        NOT NULL REFERENCES recruiter_profiles(id) ON DELETE CASCADE,
    candidate_id            UUID        NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,
    notes                   TEXT,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_saved_candidates PRIMARY KEY (id),
    CONSTRAINT uq_saved_candidate UNIQUE (recruiter_id, candidate_id)
);

CREATE INDEX IF NOT EXISTS idx_saved_recruiter ON saved_candidates (recruiter_id);

-- ── Triggers ─────────────────────────────────────────────────────────────────

CREATE TRIGGER trg_recruiter_profiles_updated_at
    BEFORE UPDATE ON recruiter_profiles
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_job_postings_updated_at
    BEFORE UPDATE ON job_postings
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_job_applications_updated_at
    BEFORE UPDATE ON job_applications
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

COMMENT ON TABLE recruiter_profiles      IS 'Recruiter identity and company information.';
COMMENT ON TABLE job_postings            IS 'Job vacancy listings created by recruiters.';
COMMENT ON TABLE job_applications        IS 'Candidate applications for specific job postings.';
COMMENT ON TABLE saved_candidates        IS 'Bookmarked candidates saved by recruiters for future roles.';
