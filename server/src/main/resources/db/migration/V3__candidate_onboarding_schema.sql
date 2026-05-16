-- =============================================================================
--  V3 — Candidate Onboarding & Identity Verification Schema
--  HireSignal — Batch 4: Candidate Module
-- =============================================================================

-- ── Enums ────────────────────────────────────────────────────────────────────

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'onboarding_step_enum') THEN
        CREATE TYPE onboarding_step_enum AS ENUM (
            'PERSONAL_INFO',
            'SKILLS_SELECTION',
            'PROFILE_DETAILS',
            'IDENTITY_VERIFICATION',
            'PORTFOLIO_LINKS',
            'VISIBILITY_SETTINGS',
            'COMPLETED'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'candidate_visibility_enum') THEN
        CREATE TYPE candidate_visibility_enum AS ENUM (
            'PUBLIC',       -- Visible to all recruiters
            'PRIVATE',      -- Not discoverable
            'VERIFIED_ONLY' -- Visible only after identity verification
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'verification_status_enum') THEN
        CREATE TYPE verification_status_enum AS ENUM (
            'PENDING',
            'IN_PROGRESS',
            'VERIFIED',
            'REJECTED',
            'EXPIRED'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'gov_id_type_enum') THEN
        CREATE TYPE gov_id_type_enum AS ENUM (
            'PASSPORT',
            'NATIONAL_ID',
            'DRIVERS_LICENSE',
            'RESIDENCE_PERMIT',
            'VOTER_ID'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'skill_level_enum') THEN
        CREATE TYPE skill_level_enum AS ENUM (
            'BEGINNER',
            'INTERMEDIATE',
            'ADVANCED',
            'EXPERT'
        );
    END IF;
END $$;

-- ── Skill Categories Table ────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS skill_categories (
    id          UUID        NOT NULL DEFAULT gen_random_uuid(),
    name        VARCHAR(100) NOT NULL,
    slug        VARCHAR(120) NOT NULL,
    description TEXT,
    icon_url    TEXT,
    parent_id   UUID        REFERENCES skill_categories(id) ON DELETE SET NULL,
    sort_order  INTEGER     NOT NULL DEFAULT 0,
    is_active   BOOLEAN     NOT NULL DEFAULT TRUE,

    -- Audit (BaseEntity)
    version     BIGINT      NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by  VARCHAR(100),
    updated_by  VARCHAR(100),
    deleted_at  TIMESTAMPTZ,

    CONSTRAINT pk_skill_categories PRIMARY KEY (id),
    CONSTRAINT uq_skill_categories_slug UNIQUE (slug)
);

CREATE INDEX IF NOT EXISTS idx_skill_categories_parent   ON skill_categories (parent_id)   WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_skill_categories_active   ON skill_categories (is_active)   WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_skill_categories_slug     ON skill_categories (slug);

CREATE TRIGGER trg_skill_categories_updated_at
    BEFORE UPDATE ON skill_categories
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Skills Table ──────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS skills (
    id          UUID        NOT NULL DEFAULT gen_random_uuid(),
    category_id UUID        NOT NULL REFERENCES skill_categories(id) ON DELETE CASCADE,
    name        VARCHAR(100) NOT NULL,
    slug        VARCHAR(120) NOT NULL,
    description TEXT,
    is_verified BOOLEAN     NOT NULL DEFAULT FALSE,  -- Curated / admin-approved
    is_active   BOOLEAN     NOT NULL DEFAULT TRUE,
    usage_count BIGINT      NOT NULL DEFAULT 0,      -- Denormalized for ordering

    -- Audit (BaseEntity)
    version     BIGINT      NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by  VARCHAR(100),
    updated_by  VARCHAR(100),
    deleted_at  TIMESTAMPTZ,

    CONSTRAINT pk_skills PRIMARY KEY (id),
    CONSTRAINT uq_skills_slug UNIQUE (slug)
);

CREATE INDEX IF NOT EXISTS idx_skills_category  ON skills (category_id)   WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_skills_active    ON skills (is_active)     WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_skills_slug      ON skills (slug);
CREATE INDEX IF NOT EXISTS idx_skills_fts       ON skills
    USING GIN (to_tsvector('english', name))   WHERE deleted_at IS NULL;

CREATE TRIGGER trg_skills_updated_at
    BEFORE UPDATE ON skills
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Candidate Profiles Table ──────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS candidate_profiles (
    id                      UUID        NOT NULL DEFAULT gen_random_uuid(),
    user_id                 UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    -- Onboarding Progress
    onboarding_step         VARCHAR(30) NOT NULL DEFAULT 'PERSONAL_INFO',
    onboarding_completed_at TIMESTAMPTZ,

    -- Professional Details
    headline                VARCHAR(200),
    bio                     TEXT,
    years_of_experience     SMALLINT,
    current_job_title       VARCHAR(150),
    current_company         VARCHAR(150),
    desired_job_title       VARCHAR(150),

    -- Location
    country                 VARCHAR(100),
    city                    VARCHAR(100),
    timezone                VARCHAR(60),
    willing_to_relocate     BOOLEAN     NOT NULL DEFAULT FALSE,
    remote_preference       VARCHAR(30),   -- ON_SITE, HYBRID, REMOTE, ANY

    -- Compensation Preferences
    salary_min              INTEGER,
    salary_max              INTEGER,
    salary_currency         VARCHAR(10) DEFAULT 'USD',
    open_to_contract        BOOLEAN     NOT NULL DEFAULT FALSE,
    open_to_full_time       BOOLEAN     NOT NULL DEFAULT TRUE,

    -- External Profiles
    linkedin_url            TEXT,
    github_url              TEXT,
    portfolio_url           TEXT,
    resume_url              TEXT,
    resume_public_id        TEXT,

    -- Visibility & Discovery
    visibility              VARCHAR(20) NOT NULL DEFAULT 'PUBLIC',
    searchable              BOOLEAN     NOT NULL DEFAULT TRUE,
    show_salary             BOOLEAN     NOT NULL DEFAULT FALSE,
    show_email              BOOLEAN     NOT NULL DEFAULT FALSE,
    show_phone              BOOLEAN     NOT NULL DEFAULT FALSE,

    -- Phone (optional, used by recruiters with verification)
    phone_number            VARCHAR(30),
    phone_verified          BOOLEAN     NOT NULL DEFAULT FALSE,

    -- Profile Completion Score (0–100, computed by service)
    completion_score        SMALLINT    NOT NULL DEFAULT 0,

    -- Verification Badge (derived from identity_verifications)
    identity_verified       BOOLEAN     NOT NULL DEFAULT FALSE,

    -- Audit (BaseEntity)
    version                 BIGINT      NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by              VARCHAR(100),
    updated_by              VARCHAR(100),
    deleted_at              TIMESTAMPTZ,

    CONSTRAINT pk_candidate_profiles PRIMARY KEY (id),
    CONSTRAINT uq_candidate_profiles_user UNIQUE (user_id),
    CONSTRAINT chk_candidate_visibility CHECK (visibility IN ('PUBLIC', 'PRIVATE', 'VERIFIED_ONLY')),
    CONSTRAINT chk_candidate_remote CHECK (
        remote_preference IS NULL OR
        remote_preference IN ('ON_SITE', 'HYBRID', 'REMOTE', 'ANY')
    ),
    CONSTRAINT chk_candidate_salary CHECK (
        salary_min IS NULL OR salary_max IS NULL OR salary_min <= salary_max
    ),
    CONSTRAINT chk_candidate_completion CHECK (completion_score BETWEEN 0 AND 100)
);

CREATE INDEX IF NOT EXISTS idx_candidate_profiles_user          ON candidate_profiles (user_id);
CREATE INDEX IF NOT EXISTS idx_candidate_profiles_visibility    ON candidate_profiles (visibility)     WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_candidate_profiles_searchable    ON candidate_profiles (searchable)    WHERE deleted_at IS NULL AND searchable = TRUE;
CREATE INDEX IF NOT EXISTS idx_candidate_profiles_onboarding    ON candidate_profiles (onboarding_step);
CREATE INDEX IF NOT EXISTS idx_candidate_profiles_verified      ON candidate_profiles (identity_verified) WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_candidate_profiles_fts ON candidate_profiles
    USING GIN (to_tsvector('english',
        COALESCE(headline, '') || ' ' ||
        COALESCE(bio, '') || ' ' ||
        COALESCE(current_job_title, '') || ' ' ||
        COALESCE(desired_job_title, '')
    ))
    WHERE deleted_at IS NULL;

CREATE TRIGGER trg_candidate_profiles_updated_at
    BEFORE UPDATE ON candidate_profiles
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Candidate Skills (junction) ────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS candidate_skills (
    id              UUID        NOT NULL DEFAULT gen_random_uuid(),
    candidate_id    UUID        NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,
    skill_id        UUID        NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    level           VARCHAR(20) NOT NULL DEFAULT 'INTERMEDIATE',
    years_used      SMALLINT,
    is_primary      BOOLEAN     NOT NULL DEFAULT FALSE,  -- Top/featured skill

    -- Audit (BaseEntity)
    version         BIGINT      NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    deleted_at      TIMESTAMPTZ,

    CONSTRAINT pk_candidate_skills PRIMARY KEY (id),
    CONSTRAINT uq_candidate_skill UNIQUE (candidate_id, skill_id),
    CONSTRAINT chk_candidate_skill_level CHECK (level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT'))
);

CREATE INDEX IF NOT EXISTS idx_candidate_skills_candidate   ON candidate_skills (candidate_id) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_candidate_skills_skill       ON candidate_skills (skill_id)     WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_candidate_skills_primary     ON candidate_skills (candidate_id, is_primary) WHERE is_primary = TRUE;

CREATE TRIGGER trg_candidate_skills_updated_at
    BEFORE UPDATE ON candidate_skills
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Portfolio Links ────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS portfolio_links (
    id              UUID        NOT NULL DEFAULT gen_random_uuid(),
    candidate_id    UUID        NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,
    title           VARCHAR(200) NOT NULL,
    url             TEXT        NOT NULL,
    description     TEXT,
    link_type       VARCHAR(30) NOT NULL DEFAULT 'PROJECT',  -- PROJECT, PUBLICATION, AWARD, OTHER
    display_order   INTEGER     NOT NULL DEFAULT 0,

    -- Audit (BaseEntity)
    version         BIGINT      NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    deleted_at      TIMESTAMPTZ,

    CONSTRAINT pk_portfolio_links PRIMARY KEY (id),
    CONSTRAINT chk_portfolio_link_type CHECK (link_type IN ('PROJECT', 'PUBLICATION', 'AWARD', 'OPEN_SOURCE', 'OTHER'))
);

CREATE INDEX IF NOT EXISTS idx_portfolio_links_candidate ON portfolio_links (candidate_id) WHERE deleted_at IS NULL;

CREATE TRIGGER trg_portfolio_links_updated_at
    BEFORE UPDATE ON portfolio_links
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Identity Verifications Table ───────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS identity_verifications (
    id                      UUID        NOT NULL DEFAULT gen_random_uuid(),
    candidate_id            UUID        NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,

    -- Verification Status
    status                  VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    rejection_reason        TEXT,
    reviewer_id             UUID        REFERENCES users(id) ON DELETE SET NULL,
    reviewed_at             TIMESTAMPTZ,

    -- Government ID
    gov_id_type             VARCHAR(30),
    gov_id_number           VARCHAR(100),   -- Encrypted in application layer
    gov_id_country          VARCHAR(100),
    gov_id_expiry_date      DATE,

    -- Document Uploads (Cloudinary private assets)
    gov_id_front_url        TEXT,
    gov_id_front_public_id  TEXT,
    gov_id_back_url         TEXT,
    gov_id_back_public_id   TEXT,

    -- Face Verification
    selfie_url              TEXT,
    selfie_public_id        TEXT,
    face_match_score        NUMERIC(5, 2),   -- 0.00 – 100.00 confidence
    face_verified           BOOLEAN NOT NULL DEFAULT FALSE,

    -- Submission Tracking
    submitted_at            TIMESTAMPTZ,
    verified_at             TIMESTAMPTZ,
    expires_at              TIMESTAMPTZ,    -- Verification validity period (e.g., 1 year)
    attempt_count           SMALLINT        NOT NULL DEFAULT 0,

    -- External Provider Reference (e.g., Onfido, Persona result ID)
    provider_reference_id   VARCHAR(255),
    provider_result         JSONB,

    -- Audit (BaseEntity)
    version                 BIGINT          NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by              VARCHAR(100),
    updated_by              VARCHAR(100),
    deleted_at              TIMESTAMPTZ,

    CONSTRAINT pk_identity_verifications PRIMARY KEY (id),
    CONSTRAINT chk_identity_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'VERIFIED', 'REJECTED', 'EXPIRED')),
    CONSTRAINT chk_gov_id_type CHECK (gov_id_type IS NULL OR gov_id_type IN (
        'PASSPORT', 'NATIONAL_ID', 'DRIVERS_LICENSE', 'RESIDENCE_PERMIT', 'VOTER_ID'
    )),
    CONSTRAINT chk_face_match_score CHECK (face_match_score IS NULL OR face_match_score BETWEEN 0 AND 100)
);

CREATE INDEX IF NOT EXISTS idx_identity_verif_candidate ON identity_verifications (candidate_id);
CREATE INDEX IF NOT EXISTS idx_identity_verif_status    ON identity_verifications (status)    WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_identity_verif_reviewer  ON identity_verifications (reviewer_id) WHERE reviewer_id IS NOT NULL;

CREATE TRIGGER trg_identity_verifications_updated_at
    BEFORE UPDATE ON identity_verifications
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Verification Badges Table ──────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS verification_badges (
    id              UUID        NOT NULL DEFAULT gen_random_uuid(),
    candidate_id    UUID        NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,
    badge_type      VARCHAR(50) NOT NULL,   -- IDENTITY_VERIFIED, SKILL_ASSESSED, etc.
    badge_label     VARCHAR(100) NOT NULL,
    awarded_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at      TIMESTAMPTZ,
    is_active       BOOLEAN     NOT NULL DEFAULT TRUE,
    metadata        JSONB,

    -- Audit (BaseEntity)
    version         BIGINT      NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    deleted_at      TIMESTAMPTZ,

    CONSTRAINT pk_verification_badges PRIMARY KEY (id),
    CONSTRAINT uq_verification_badge UNIQUE (candidate_id, badge_type)
);

CREATE INDEX IF NOT EXISTS idx_verification_badges_candidate ON verification_badges (candidate_id) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_verification_badges_active    ON verification_badges (is_active)   WHERE deleted_at IS NULL;

CREATE TRIGGER trg_verification_badges_updated_at
    BEFORE UPDATE ON verification_badges
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Seed: Skill Categories ─────────────────────────────────────────────────────

INSERT INTO skill_categories (id, name, slug, description, sort_order) VALUES
    (gen_random_uuid(), 'Software Engineering',    'software-engineering',    'Programming languages, frameworks, and dev tools',         1),
    (gen_random_uuid(), 'Data & AI',               'data-ai',                 'Data science, machine learning, and artificial intelligence',2),
    (gen_random_uuid(), 'Design & UX',             'design-ux',               'Product design, UI/UX, and visual design',                 3),
    (gen_random_uuid(), 'Product Management',      'product-management',      'Product strategy, roadmapping, and agile methodologies',   4),
    (gen_random_uuid(), 'DevOps & Cloud',          'devops-cloud',            'Infrastructure, cloud platforms, and CI/CD',               5),
    (gen_random_uuid(), 'Cybersecurity',           'cybersecurity',           'Security engineering, penetration testing, and compliance',6),
    (gen_random_uuid(), 'Marketing & Growth',      'marketing-growth',        'Digital marketing, SEO, and growth strategies',            7),
    (gen_random_uuid(), 'Sales & Business Dev',    'sales-business-dev',      'Sales, CRM, and business development',                     8),
    (gen_random_uuid(), 'Finance & Accounting',    'finance-accounting',      'Financial analysis, accounting, and compliance',           9),
    (gen_random_uuid(), 'Operations & Management', 'operations-management',   'Project management, operations, and team leadership',      10)
ON CONFLICT (slug) DO NOTHING;

COMMENT ON TABLE candidate_profiles         IS 'Extended candidate profiles linked to the core users table.';
COMMENT ON TABLE skill_categories           IS 'Hierarchical skill taxonomy — top-level and sub-categories.';
COMMENT ON TABLE skills                     IS 'Individual skills belonging to a category.';
COMMENT ON TABLE candidate_skills           IS 'Junction table linking candidates to their selected skills with proficiency level.';
COMMENT ON TABLE portfolio_links            IS 'External project and portfolio links attached to candidate profiles.';
COMMENT ON TABLE identity_verifications     IS 'Identity verification records with government ID uploads and face verification data.';
COMMENT ON TABLE verification_badges        IS 'Badges awarded to candidates upon completing verification milestones.';
