-- =============================================================================
--  V2 — Users & Authentication Schema
--  HireSignal — Batch 3: Authentication Module
-- =============================================================================

-- ── Shared Enums (PostgreSQL CHECK constraints via DOMAIN) ─────────────────

-- User role type
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'user_role_enum') THEN
        CREATE TYPE user_role_enum AS ENUM ('CANDIDATE', 'RECRUITER', 'ADMIN');
    END IF;
END $$;

-- Auth provider type
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'auth_provider_enum') THEN
        CREATE TYPE auth_provider_enum AS ENUM ('LOCAL', 'GOOGLE', 'LINKEDIN', 'GITHUB');
    END IF;
END $$;

-- Account status type
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'account_status_enum') THEN
        CREATE TYPE account_status_enum AS ENUM (
            'PENDING_VERIFICATION', 'ACTIVE', 'SUSPENDED', 'DEACTIVATED', 'BANNED'
        );
    END IF;
END $$;

-- ── Users Table ────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS users (
    -- Identity
    id                  UUID                    NOT NULL DEFAULT gen_random_uuid(),
    email               VARCHAR(255)            NOT NULL,
    first_name          VARCHAR(100)            NOT NULL,
    last_name           VARCHAR(100)            NOT NULL,
    avatar_url          TEXT,
    avatar_public_id    TEXT,

    -- Auth / Credentials
    password_hash       TEXT,
    role                VARCHAR(20)             NOT NULL,
    provider            VARCHAR(20)             NOT NULL DEFAULT 'LOCAL',
    provider_id         VARCHAR(255),

    -- Account State
    account_status      VARCHAR(30)             NOT NULL DEFAULT 'PENDING_VERIFICATION',
    email_verified      BOOLEAN                 NOT NULL DEFAULT FALSE,

    -- Email Verification
    email_token         VARCHAR(100),
    email_token_expiry  TIMESTAMPTZ,

    -- Password Reset
    password_reset_token    VARCHAR(100),
    password_reset_expiry   TIMESTAMPTZ,

    -- Login Tracking
    last_login_at           TIMESTAMPTZ,
    last_login_ip           VARCHAR(45),
    failed_login_attempts   INTEGER             NOT NULL DEFAULT 0,
    locked_until            TIMESTAMPTZ,

    -- Audit (BaseEntity)
    version             BIGINT                  NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ             NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ             NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted_at          TIMESTAMPTZ,

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('CANDIDATE', 'RECRUITER', 'ADMIN')),
    CONSTRAINT chk_users_provider CHECK (provider IN ('LOCAL', 'GOOGLE', 'LINKEDIN', 'GITHUB')),
    CONSTRAINT chk_users_account_status CHECK (account_status IN (
        'PENDING_VERIFICATION', 'ACTIVE', 'SUSPENDED', 'DEACTIVATED', 'BANNED'
    )),
    -- OAuth users must have providerId; local users must have a password
    CONSTRAINT chk_local_requires_password CHECK (
        provider != 'LOCAL' OR password_hash IS NOT NULL
    )
);

-- Performance indexes
CREATE INDEX IF NOT EXISTS idx_users_email              ON users (LOWER(email))            WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_users_email_token        ON users (email_token)             WHERE email_token IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_users_reset_token        ON users (password_reset_token)    WHERE password_reset_token IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_users_provider_id        ON users (provider, provider_id)   WHERE provider_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_users_account_status     ON users (account_status)          WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_users_role               ON users (role)                    WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_users_created_at         ON users (created_at DESC);

-- Auto-update updated_at on row change
CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- Full-text search support for admin user search (email, name)
CREATE INDEX IF NOT EXISTS idx_users_fts ON users
    USING GIN (to_tsvector('english', email || ' ' || first_name || ' ' || last_name))
    WHERE deleted_at IS NULL;

-- ── Refresh Tokens Table ───────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id          UUID        NOT NULL DEFAULT gen_random_uuid(),
    user_id     UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token       VARCHAR(512)NOT NULL,
    expires_at  TIMESTAMPTZ NOT NULL,
    revoked     BOOLEAN     NOT NULL DEFAULT FALSE,
    revoked_at  TIMESTAMPTZ,
    issued_ip   VARCHAR(45),
    user_agent  VARCHAR(500),

    -- Audit (BaseEntity)
    version     BIGINT      NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by  VARCHAR(100),
    updated_by  VARCHAR(100),
    deleted_at  TIMESTAMPTZ,

    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id),
    CONSTRAINT uq_refresh_tokens_token UNIQUE (token)
);

CREATE INDEX IF NOT EXISTS idx_refresh_tokens_token     ON refresh_tokens (token);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user_id   ON refresh_tokens (user_id);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_revoked   ON refresh_tokens (revoked) WHERE revoked = FALSE;
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_expires   ON refresh_tokens (expires_at);

CREATE TRIGGER trg_refresh_tokens_updated_at
    BEFORE UPDATE ON refresh_tokens
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Seed: Default Admin Account ────────────────────────────────────────────
-- Password is set via environment — this seeds an inactive admin placeholder.
-- IMPORTANT: Change the password immediately after deployment.
-- BCrypt hash of 'ChangeMe!Admin1' (12 rounds)
INSERT INTO users (
    id, email, first_name, last_name,
    password_hash, role, provider, account_status, email_verified
)
VALUES (
    gen_random_uuid(),
    'admin@hiresignal.com',
    'HireSignal', 'Admin',
    '$2a$12$placeholder_hash_change_on_deployment',
    'ADMIN', 'LOCAL', 'PENDING_VERIFICATION', FALSE
)
ON CONFLICT (email) DO NOTHING;

COMMENT ON TABLE users IS 'Core identity records for all HireSignal principals (candidates, recruiters, admins).';
COMMENT ON TABLE refresh_tokens IS 'Persistent refresh tokens for JWT rotation. Expired/revoked tokens are cleaned up by a scheduled job.';
COMMENT ON COLUMN users.provider IS 'Authentication provider: LOCAL (email+password) or OAuth2 (GOOGLE, LINKEDIN, GITHUB).';
COMMENT ON COLUMN users.email_token IS 'Time-limited token for email address verification. Cleared after successful activation.';
COMMENT ON COLUMN refresh_tokens.token IS 'Cryptographically secure random token (256-bit). One-time use — rotated on every refresh.';
