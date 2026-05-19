-- =============================================================================
--  V9 — Admin System & Fraud Monitoring Schema
--  HireSignal — Batch 10: Admin Module
-- =============================================================================

-- ── Enums ────────────────────────────────────────────────────────────────────

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'fraud_severity_enum') THEN
        CREATE TYPE fraud_severity_enum AS ENUM (
            'LOW',
            'MEDIUM',
            'HIGH',
            'CRITICAL'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'moderation_type_enum') THEN
        CREATE TYPE moderation_type_enum AS ENUM (
            'USER_SUSPENSION',
            'ASSESSMENT_REVIEW',
            'IDENTITY_VERIFICATION',
            'COMPANY_VERIFICATION'
        );
    END IF;
END $$;

-- ── Platform Audit Logs Table ────────────────────────────────────────────────
-- Global audit trail for sensitive actions.

CREATE TABLE IF NOT EXISTS platform_audit_logs (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    actor_id            UUID        NOT NULL REFERENCES users(id),
    target_id           UUID,                   -- The entity being affected
    target_type         VARCHAR(50),            -- e.g., "USER", "ASSESSMENT", "JOB"

    action              VARCHAR(100) NOT NULL,
    description         TEXT,
    ip_address          VARCHAR(45),
    user_agent          TEXT,
    metadata            JSONB,                  -- Before/After states

    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_audit_logs PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_audit_actor ON platform_audit_logs (actor_id);
CREATE INDEX IF NOT EXISTS idx_audit_action ON platform_audit_logs (action);

-- ── Fraud Signals Table ──────────────────────────────────────────────────────
-- Aggregated red flags from assessments and user behavior.

CREATE TABLE IF NOT EXISTS fraud_signals (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    user_id             UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    session_id          UUID,                   -- If related to an assessment session

    signal_type         VARCHAR(100) NOT NULL,  -- e.g., "MULTIPLE_IP_DURING_SESSION"
    severity            VARCHAR(20)  NOT NULL DEFAULT 'MEDIUM',
    evidence            JSONB,                  -- Raw data or logs proving the signal
    is_resolved         BOOLEAN      NOT NULL DEFAULT FALSE,
    resolution_notes    TEXT,

    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_fraud_signals PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_fraud_user ON fraud_signals (user_id);
CREATE INDEX IF NOT EXISTS idx_fraud_severity ON fraud_signals (severity);

-- ── Risk Scores Table ────────────────────────────────────────────────────────
-- Real-time risk profile for actors.

CREATE TABLE IF NOT EXISTS risk_scores (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    user_id             UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    composite_risk      NUMERIC(5, 2) NOT NULL DEFAULT 0, -- 0-100
    risk_factors        JSONB,                  -- Breakdown: behavior, integrity, velocity

    last_updated_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_risk_scores PRIMARY KEY (id),
    CONSTRAINT uq_risk_user UNIQUE (user_id)
);

-- ── Moderation Cases Table ────────────────────────────────────────────────────
-- Tickets for admins to review flagged content or verification.

CREATE TABLE IF NOT EXISTS moderation_cases (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    target_id           UUID        NOT NULL,
    target_type         VARCHAR(50) NOT NULL,
    case_type           VARCHAR(50) NOT NULL,

    status              VARCHAR(20) NOT NULL DEFAULT 'OPEN', -- OPEN, IN_REVIEW, CLOSED
    priority            VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    
    assigned_admin_id   UUID        REFERENCES users(id),
    notes               TEXT,
    
    -- Audit (BaseEntity)
    version             BIGINT      NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted_at          TIMESTAMPTZ,

    CONSTRAINT pk_moderation_cases PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_mod_status ON moderation_cases (status);
CREATE INDEX IF NOT EXISTS idx_mod_target ON moderation_cases (target_id);

-- ── Triggers ─────────────────────────────────────────────────────────────────

CREATE TRIGGER trg_moderation_cases_updated_at
    BEFORE UPDATE ON moderation_cases
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

COMMENT ON TABLE platform_audit_logs IS 'Global activity audit logs for administrative and sensitive actions.';
COMMENT ON TABLE fraud_signals       IS 'Red flags and automated fraud detections across the platform.';
COMMENT ON TABLE risk_scores        IS 'Calculated risk profiles for users based on behavioral and integrity signals.';
COMMENT ON TABLE moderation_cases    IS 'Administrative review cases for moderation, verification, and fraud investigation.';
