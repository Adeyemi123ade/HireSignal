-- =============================================================================
--  V8 — Hiring Pipeline & Talent Explorer Schema
--  HireSignal — Batch 9: Pipeline Module
-- =============================================================================

-- ── Enums ────────────────────────────────────────────────────────────────────

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'interview_status_enum') THEN
        CREATE TYPE interview_status_enum AS ENUM (
            'SCHEDULED',
            'COMPLETED',
            'CANCELLED',
            'NO_SHOW'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'offer_status_enum') THEN
        CREATE TYPE offer_status_enum AS ENUM (
            'DRAFT',
            'SENT',
            'ACCEPTED',
            'REJECTED',
            'EXPIRED'
        );
    END IF;
END $$;

-- ── Hiring Pipelines Table ──────────────────────────────────────────────────
-- Jobs can have custom pipeline configurations.

CREATE TABLE IF NOT EXISTS hiring_pipelines (
    id                      UUID        NOT NULL DEFAULT gen_random_uuid(),
    job_id                  UUID        NOT NULL REFERENCES job_postings(id) ON DELETE CASCADE,
    
    -- Config
    custom_stages           JSONB,                  -- Optional override for standard stages

    -- Audit (BaseEntity)
    version                 BIGINT      NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by              VARCHAR(100),
    updated_by              VARCHAR(100),
    deleted_at              TIMESTAMPTZ,

    CONSTRAINT pk_hiring_pipelines PRIMARY KEY (id),
    CONSTRAINT uq_pipeline_job UNIQUE (job_id)
);

-- ── Interview Schedules Table ────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS interview_schedules (
    id                      UUID        NOT NULL DEFAULT gen_random_uuid(),
    application_id          UUID        NOT NULL REFERENCES job_applications(id) ON DELETE CASCADE,
    recruiter_id            UUID        NOT NULL REFERENCES recruiter_profiles(id),

    title                   VARCHAR(200) NOT NULL,
    start_time              TIMESTAMPTZ  NOT NULL,
    end_time                TIMESTAMPTZ  NOT NULL,
    meeting_link            TEXT,
    location                VARCHAR(250),           -- "Zoom", "Office", etc.
    status                  VARCHAR(20)  NOT NULL DEFAULT 'SCHEDULED',

    -- Notes
    interviewer_notes       TEXT,
    feedback_rating         SMALLINT,               -- 1-5

    -- Audit (BaseEntity)
    version                 BIGINT      NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by              VARCHAR(100),
    updated_by              VARCHAR(100),
    deleted_at              TIMESTAMPTZ,

    CONSTRAINT pk_interviews PRIMARY KEY (id),
    CONSTRAINT chk_interview_status CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED', 'NO_SHOW'))
);

CREATE INDEX IF NOT EXISTS idx_interviews_app ON interview_schedules (application_id);
CREATE INDEX IF NOT EXISTS idx_interviews_rec ON interview_schedules (recruiter_id);

-- ── Job Offers Table ─────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS job_offers (
    id                      UUID        NOT NULL DEFAULT gen_random_uuid(),
    application_id          UUID        NOT NULL REFERENCES job_applications(id) ON DELETE CASCADE,

    base_salary             NUMERIC(15, 2) NOT NULL,
    currency                VARCHAR(10)    DEFAULT 'USD',
    equity_info             TEXT,
    joining_date            DATE,
    expiration_date         TIMESTAMPTZ,

    offer_letter_url        TEXT,
    status                  VARCHAR(20)    NOT NULL DEFAULT 'DRAFT',

    -- Audit (BaseEntity)
    version                 BIGINT      NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by              VARCHAR(100),
    updated_by              VARCHAR(100),
    deleted_at              TIMESTAMPTZ,

    CONSTRAINT pk_job_offers PRIMARY KEY (id),
    CONSTRAINT chk_offer_status CHECK (status IN ('DRAFT', 'SENT', 'ACCEPTED', 'REJECTED', 'EXPIRED'))
);

CREATE INDEX IF NOT EXISTS idx_offers_app ON job_offers (application_id);

-- ── Triggers ─────────────────────────────────────────────────────────────────

CREATE TRIGGER trg_hiring_pipelines_updated_at
    BEFORE UPDATE ON hiring_pipelines
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_interview_schedules_updated_at
    BEFORE UPDATE ON interview_schedules
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_job_offers_updated_at
    BEFORE UPDATE ON job_offers
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

COMMENT ON TABLE hiring_pipelines    IS 'Workflow pipeline configurations for specific job postings.';
COMMENT ON TABLE interview_schedules IS 'Scheduled interviews and recruiter feedback logs.';
COMMENT ON TABLE job_offers          IS 'Formal employment offers sent to candidates through the platform.';
