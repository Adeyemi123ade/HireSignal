-- =============================================================================
--  V6 — Public Talent Passport & Certificates Schema
--  HireSignal — Batch 7: Public Profile Module
-- =============================================================================

-- ── Enums ────────────────────────────────────────────────────────────────────

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'passport_visibility_enum') THEN
        CREATE TYPE passport_visibility_enum AS ENUM (
            'PRIVATE',      -- Only the candidate can see it
            'RECRUITERS',   -- All authenticated recruiters
            'PUBLIC'        -- Anyone with the link
        );
    END IF;
END $$;

-- ── Public Talent Passports Table ─────────────────────────────────────────────
-- Configuration for the shareable public profile.

CREATE TABLE IF NOT EXISTS public_talent_passports (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    candidate_id        UUID        NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,

    -- Identity & URL
    slug                VARCHAR(100) NOT NULL,          -- e.g., "jane-doe-92"
    visibility          VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',

    -- Customization (which sections to show publicly)
    show_competencies   BOOLEAN     NOT NULL DEFAULT TRUE,
    show_trust_score    BOOLEAN     NOT NULL DEFAULT TRUE,
    show_certificates   BOOLEAN     NOT NULL DEFAULT TRUE,
    show_portfolio      BOOLEAN     NOT NULL DEFAULT TRUE,
    show_experience     BOOLEAN     NOT NULL DEFAULT TRUE,
    show_contact_info   BOOLEAN     NOT NULL DEFAULT FALSE,

    -- Analytics
    view_count          INTEGER     NOT NULL DEFAULT 0,
    last_viewed_at      TIMESTAMPTZ,

    -- Audit (BaseEntity)
    version             BIGINT      NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted_at          TIMESTAMPTZ,

    CONSTRAINT pk_talent_passports PRIMARY KEY (id),
    CONSTRAINT uq_passport_candidate UNIQUE (candidate_id),
    CONSTRAINT uq_passport_slug UNIQUE (slug)
);

CREATE INDEX IF NOT EXISTS idx_passport_slug ON public_talent_passports (slug);
CREATE INDEX IF NOT EXISTS idx_passport_visibility ON public_talent_passports (visibility);

-- ── Certificates Table ────────────────────────────────────────────────────────
-- Verified credentials awarded by HireSignal.

CREATE TABLE IF NOT EXISTS certificates (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    candidate_id        UUID        NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,

    -- Identity
    title               VARCHAR(200) NOT NULL,
    verification_id     VARCHAR(50)  NOT NULL,          -- e.g., "HS-2026-X9A2-B7C8"
    qr_code_url         TEXT,

    -- Content
    issue_date          DATE        NOT NULL DEFAULT CURRENT_DATE,
    expiry_date         DATE,
    
    skill_domain        VARCHAR(100) NOT NULL,
    competency_level    VARCHAR(20) NOT NULL,           -- NOVICE, INTERMEDIATE, etc.
    score_percentage    NUMERIC(5, 2),

    -- Assets
    pdf_url             TEXT,                           -- Cloudinary link to generated PDF
    image_url           TEXT,                           -- Image preview for social sharing

    -- Metadata
    is_revoked          BOOLEAN     NOT NULL DEFAULT FALSE,
    revocation_reason   TEXT,

    -- Audit (BaseEntity)
    version             BIGINT      NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted_at          TIMESTAMPTZ,

    CONSTRAINT pk_certificates PRIMARY KEY (id),
    CONSTRAINT uq_certificate_verification UNIQUE (verification_id)
);

CREATE INDEX IF NOT EXISTS idx_certificate_candidate ON certificates (candidate_id);
CREATE INDEX IF NOT EXISTS idx_certificate_verif_id ON certificates (verification_id);

-- ── Triggers ─────────────────────────────────────────────────────────────────

CREATE TRIGGER trg_talent_passports_updated_at
    BEFORE UPDATE ON public_talent_passports
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_certificates_updated_at
    BEFORE UPDATE ON certificates
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

COMMENT ON TABLE public_talent_passports IS 'Public-facing shareable profiles with customizable visibility settings.';
COMMENT ON TABLE certificates            IS 'Verified competency certificates awarded to candidates with unique verification IDs.';
