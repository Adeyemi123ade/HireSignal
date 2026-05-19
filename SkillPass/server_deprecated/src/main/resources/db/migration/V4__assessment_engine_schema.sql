-- =============================================================================
--  V4 — Assessment Engine Schema
--  HireSignal — Batch 5: Assessment Engine
-- =============================================================================

-- ── Enums ────────────────────────────────────────────────────────────────────

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'question_type_enum') THEN
        CREATE TYPE question_type_enum AS ENUM (
            'MCQ',
            'SCENARIO',
            'TECHNICAL',
            'BEHAVIORAL',
            'VIDEO_RESPONSE'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'difficulty_level_enum') THEN
        CREATE TYPE difficulty_level_enum AS ENUM (
            'EASY',
            'MEDIUM',
            'HARD',
            'EXPERT'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'assessment_status_enum') THEN
        CREATE TYPE assessment_status_enum AS ENUM (
            'DRAFT',
            'PUBLISHED',
            'ARCHIVED'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'session_status_enum') THEN
        CREATE TYPE session_status_enum AS ENUM (
            'INVITED',
            'STARTED',
            'IN_PROGRESS',
            'PAUSED',
            'SUBMITTED',
            'TIMED_OUT',
            'ABANDONED',
            'EVALUATED'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'integrity_event_type_enum') THEN
        CREATE TYPE integrity_event_type_enum AS ENUM (
            'TAB_SWITCH',
            'WINDOW_BLUR',
            'COPY_PASTE_ATTEMPT',
            'KEYBOARD_SHORTCUT',
            'FULLSCREEN_EXIT',
            'DEVTOOLS_OPEN',
            'MULTIPLE_FACES_DETECTED',
            'NO_FACE_DETECTED',
            'PHONE_DETECTED',
            'GAZE_AWAY',
            'RAPID_ANSWER_CHANGE'
        );
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'question_source_enum') THEN
        CREATE TYPE question_source_enum AS ENUM (
            'AI_GENERATED',
            'HUMAN_AUTHORED',
            'IMPORTED'
        );
    END IF;
END $$;

-- ── Assessments Table ────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS assessments (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),

    -- Identity
    title               VARCHAR(300) NOT NULL,
    description         TEXT,
    slug                VARCHAR(320),

    -- Configuration
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    duration_minutes    SMALLINT    NOT NULL DEFAULT 30,   -- Total allowed time
    max_attempts        SMALLINT    NOT NULL DEFAULT 1,
    passing_score       SMALLINT    NOT NULL DEFAULT 70,   -- 0–100 percentage
    shuffle_questions   BOOLEAN     NOT NULL DEFAULT TRUE,
    shuffle_options     BOOLEAN     NOT NULL DEFAULT TRUE,
    show_results        BOOLEAN     NOT NULL DEFAULT TRUE,  -- Show score to candidate after submit

    -- Domain
    skill_domain        VARCHAR(200),                      -- e.g., "Backend Engineering"
    target_level        VARCHAR(20),                       -- e.g., "JUNIOR", "MID", "SENIOR"

    -- AI Generation
    ai_generated        BOOLEAN     NOT NULL DEFAULT FALSE,
    ai_prompt_metadata  JSONB,                             -- Metadata used to generate questions

    -- Question count (denormalized)
    question_count      SMALLINT    NOT NULL DEFAULT 0,

    -- Webcam / Anti-Cheat Settings
    webcam_required     BOOLEAN     NOT NULL DEFAULT FALSE,
    full_screen_required BOOLEAN    NOT NULL DEFAULT TRUE,
    max_integrity_violations SMALLINT NOT NULL DEFAULT 5,  -- Auto-flag threshold

    -- Creator (Recruiter or Admin)
    created_by_user_id  UUID        REFERENCES users(id) ON DELETE SET NULL,

    -- Audit (BaseEntity)
    version             BIGINT      NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted_at          TIMESTAMPTZ,

    CONSTRAINT pk_assessments PRIMARY KEY (id),
    CONSTRAINT uq_assessments_slug UNIQUE (slug),
    CONSTRAINT chk_assessment_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    CONSTRAINT chk_duration CHECK (duration_minutes BETWEEN 1 AND 480),
    CONSTRAINT chk_passing_score CHECK (passing_score BETWEEN 0 AND 100),
    CONSTRAINT chk_max_attempts CHECK (max_attempts BETWEEN 1 AND 10)
);

CREATE INDEX IF NOT EXISTS idx_assessments_status      ON assessments (status)          WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_assessments_domain      ON assessments (skill_domain)    WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_assessments_creator     ON assessments (created_by_user_id);
CREATE INDEX IF NOT EXISTS idx_assessments_slug        ON assessments (slug)            WHERE slug IS NOT NULL;

CREATE TRIGGER trg_assessments_updated_at
    BEFORE UPDATE ON assessments
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Questions Table ──────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS questions (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    assessment_id       UUID        NOT NULL REFERENCES assessments(id) ON DELETE CASCADE,

    -- Content
    question_type       VARCHAR(20) NOT NULL,
    question_text       TEXT        NOT NULL,
    explanation         TEXT,                              -- Shown after submission (if show_results = true)
    hint                TEXT,                              -- Optional candidate hint

    -- Configuration
    difficulty          VARCHAR(10) NOT NULL DEFAULT 'MEDIUM',
    points              SMALLINT    NOT NULL DEFAULT 10,
    display_order       SMALLINT    NOT NULL DEFAULT 0,
    time_limit_seconds  INTEGER,                           -- Per-question timer (null = use assessment timer)

    -- Source
    source              VARCHAR(20) NOT NULL DEFAULT 'HUMAN_AUTHORED',
    ai_model_version    VARCHAR(100),                      -- e.g., "gpt-4o-2024-05-13"
    ai_generation_metadata JSONB,

    -- Video Response settings (only when question_type = VIDEO_RESPONSE)
    video_prep_seconds  SMALLINT,                          -- Prep time before recording
    video_max_duration  SMALLINT,                          -- Max seconds for the recording
    video_max_retakes   SMALLINT DEFAULT 2,

    -- For MCQ / SCENARIO: correct option handled via question_options
    -- For TECHNICAL / BEHAVIORAL: evaluated by AI (no fixed answer)
    requires_ai_evaluation BOOLEAN NOT NULL DEFAULT FALSE,

    -- Audit (BaseEntity)
    version             BIGINT      NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted_at          TIMESTAMPTZ,

    CONSTRAINT pk_questions PRIMARY KEY (id),
    CONSTRAINT chk_question_type CHECK (question_type IN (
        'MCQ', 'SCENARIO', 'TECHNICAL', 'BEHAVIORAL', 'VIDEO_RESPONSE'
    )),
    CONSTRAINT chk_difficulty CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD', 'EXPERT')),
    CONSTRAINT chk_points CHECK (points BETWEEN 1 AND 100),
    CONSTRAINT chk_source CHECK (source IN ('AI_GENERATED', 'HUMAN_AUTHORED', 'IMPORTED'))
);

CREATE INDEX IF NOT EXISTS idx_questions_assessment ON questions (assessment_id) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_questions_type       ON questions (question_type);
CREATE INDEX IF NOT EXISTS idx_questions_order      ON questions (assessment_id, display_order);

CREATE TRIGGER trg_questions_updated_at
    BEFORE UPDATE ON questions
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Question Options Table ───────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS question_options (
    id              UUID        NOT NULL DEFAULT gen_random_uuid(),
    question_id     UUID        NOT NULL REFERENCES questions(id) ON DELETE CASCADE,

    option_text     TEXT        NOT NULL,
    option_key      VARCHAR(10) NOT NULL,               -- A, B, C, D or 1,2,3,4
    is_correct      BOOLEAN     NOT NULL DEFAULT FALSE,
    explanation     TEXT,                               -- Why this option is correct/incorrect
    display_order   SMALLINT    NOT NULL DEFAULT 0,

    -- Audit (BaseEntity)
    version         BIGINT      NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    deleted_at      TIMESTAMPTZ,

    CONSTRAINT pk_question_options PRIMARY KEY (id),
    CONSTRAINT uq_option_key UNIQUE (question_id, option_key)
);

CREATE INDEX IF NOT EXISTS idx_question_options_question ON question_options (question_id) WHERE deleted_at IS NULL;

CREATE TRIGGER trg_question_options_updated_at
    BEFORE UPDATE ON question_options
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Assessment Invitations Table ─────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS assessment_invitations (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    assessment_id       UUID        NOT NULL REFERENCES assessments(id) ON DELETE CASCADE,
    candidate_id        UUID        NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,
    invited_by_user_id  UUID        REFERENCES users(id) ON DELETE SET NULL,

    invitation_token    VARCHAR(128) NOT NULL,           -- Secure token for invite link
    status              VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    message             TEXT,                            -- Optional personal message from recruiter
    invited_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    expires_at          TIMESTAMPTZ,
    accepted_at         TIMESTAMPTZ,

    -- Audit (BaseEntity)
    version             BIGINT      NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted_at          TIMESTAMPTZ,

    CONSTRAINT pk_assessment_invitations PRIMARY KEY (id),
    CONSTRAINT uq_invitation_token UNIQUE (invitation_token),
    CONSTRAINT uq_invitation_candidate UNIQUE (assessment_id, candidate_id),
    CONSTRAINT chk_invitation_status CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED', 'EXPIRED'))
);

CREATE INDEX IF NOT EXISTS idx_invitations_assessment ON assessment_invitations (assessment_id);
CREATE INDEX IF NOT EXISTS idx_invitations_candidate  ON assessment_invitations (candidate_id);
CREATE INDEX IF NOT EXISTS idx_invitations_token      ON assessment_invitations (invitation_token);
CREATE INDEX IF NOT EXISTS idx_invitations_status     ON assessment_invitations (status) WHERE deleted_at IS NULL;

CREATE TRIGGER trg_assessment_invitations_updated_at
    BEFORE UPDATE ON assessment_invitations
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Assessment Sessions Table ────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS assessment_sessions (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    assessment_id       UUID        NOT NULL REFERENCES assessments(id) ON DELETE CASCADE,
    candidate_id        UUID        NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,
    invitation_id       UUID        REFERENCES assessment_invitations(id) ON DELETE SET NULL,

    -- Session State
    status              VARCHAR(20) NOT NULL DEFAULT 'INVITED',
    attempt_number      SMALLINT    NOT NULL DEFAULT 1,

    -- Question Order (shuffled UUIDs serialized as JSONB array)
    question_order      JSONB,                           -- ["uuid1","uuid2",...] — randomized per session

    -- Timing
    started_at          TIMESTAMPTZ,
    last_active_at      TIMESTAMPTZ,
    submitted_at        TIMESTAMPTZ,
    expires_at          TIMESTAMPTZ,                     -- started_at + duration_minutes

    -- Anti-Cheat / Integrity
    integrity_violations SMALLINT   NOT NULL DEFAULT 0,
    flagged_for_review  BOOLEAN     NOT NULL DEFAULT FALSE,
    webcam_enabled      BOOLEAN     NOT NULL DEFAULT FALSE,

    -- Browser / Environment Fingerprint
    browser_fingerprint JSONB,                           -- {userAgent, resolution, timezone, ...}
    ip_address          VARCHAR(45),
    user_agent          VARCHAR(500),

    -- Auto-save: last saved question index
    last_saved_question_index SMALLINT NOT NULL DEFAULT 0,

    -- Audit (BaseEntity)
    version             BIGINT      NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted_at          TIMESTAMPTZ,

    CONSTRAINT pk_assessment_sessions PRIMARY KEY (id),
    CONSTRAINT chk_session_status CHECK (status IN (
        'INVITED', 'STARTED', 'IN_PROGRESS', 'PAUSED', 'SUBMITTED',
        'TIMED_OUT', 'ABANDONED', 'EVALUATED'
    ))
);

CREATE INDEX IF NOT EXISTS idx_sessions_assessment  ON assessment_sessions (assessment_id);
CREATE INDEX IF NOT EXISTS idx_sessions_candidate   ON assessment_sessions (candidate_id);
CREATE INDEX IF NOT EXISTS idx_sessions_status      ON assessment_sessions (status)      WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_sessions_expires     ON assessment_sessions (expires_at)  WHERE status = 'IN_PROGRESS';
CREATE UNIQUE INDEX IF NOT EXISTS idx_sessions_active_unique
    ON assessment_sessions (candidate_id, assessment_id)
    WHERE status IN ('STARTED', 'IN_PROGRESS', 'PAUSED');

CREATE TRIGGER trg_assessment_sessions_updated_at
    BEFORE UPDATE ON assessment_sessions
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Candidate Responses Table ────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS candidate_responses (
    id              UUID        NOT NULL DEFAULT gen_random_uuid(),
    session_id      UUID        NOT NULL REFERENCES assessment_sessions(id) ON DELETE CASCADE,
    question_id     UUID        NOT NULL REFERENCES questions(id) ON DELETE CASCADE,

    -- For MCQ / SCENARIO: selected option ID(s)
    selected_option_id  UUID    REFERENCES question_options(id) ON DELETE SET NULL,
    selected_option_ids JSONB,                           -- For multi-select (future use)

    -- For TECHNICAL / BEHAVIORAL: free-text answer
    text_response   TEXT,

    -- Scoring
    is_correct      BOOLEAN,                             -- null = pending AI evaluation
    points_awarded  SMALLINT,

    -- Timing
    time_spent_seconds INTEGER NOT NULL DEFAULT 0,
    first_answered_at  TIMESTAMPTZ,
    last_modified_at   TIMESTAMPTZ,
    answer_change_count SMALLINT NOT NULL DEFAULT 0,     -- Anti-cheat: rapid changes flagged

    -- Auto-save state
    is_auto_saved   BOOLEAN     NOT NULL DEFAULT FALSE,

    -- Audit (BaseEntity)
    version         BIGINT      NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    deleted_at      TIMESTAMPTZ,

    CONSTRAINT pk_candidate_responses PRIMARY KEY (id),
    CONSTRAINT uq_session_question_response UNIQUE (session_id, question_id)
);

CREATE INDEX IF NOT EXISTS idx_responses_session  ON candidate_responses (session_id);
CREATE INDEX IF NOT EXISTS idx_responses_question ON candidate_responses (question_id);

CREATE TRIGGER trg_candidate_responses_updated_at
    BEFORE UPDATE ON candidate_responses
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Video Responses Table ────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS video_responses (
    id              UUID        NOT NULL DEFAULT gen_random_uuid(),
    response_id     UUID        NOT NULL REFERENCES candidate_responses(id) ON DELETE CASCADE,
    session_id      UUID        NOT NULL REFERENCES assessment_sessions(id) ON DELETE CASCADE,

    -- Cloudinary Video Asset
    video_url       TEXT,
    video_public_id TEXT,
    thumbnail_url   TEXT,
    duration_seconds SMALLINT,
    file_size_bytes BIGINT,

    -- Upload State
    upload_status   VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, UPLOADING, COMPLETE, FAILED
    retake_number   SMALLINT    NOT NULL DEFAULT 1,

    -- AI Evaluation
    ai_transcript   TEXT,                                -- Auto-transcribed text
    ai_evaluation   JSONB,                               -- Structured AI analysis result
    ai_score        NUMERIC(5, 2),                       -- 0–100

    -- Audit (BaseEntity)
    version         BIGINT      NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    deleted_at      TIMESTAMPTZ,

    CONSTRAINT pk_video_responses PRIMARY KEY (id),
    CONSTRAINT chk_video_upload_status CHECK (upload_status IN ('PENDING', 'UPLOADING', 'COMPLETE', 'FAILED'))
);

CREATE INDEX IF NOT EXISTS idx_video_responses_session  ON video_responses (session_id);
CREATE INDEX IF NOT EXISTS idx_video_responses_response ON video_responses (response_id);

CREATE TRIGGER trg_video_responses_updated_at
    BEFORE UPDATE ON video_responses
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ── Session Integrity Events Table ───────────────────────────────────────────

CREATE TABLE IF NOT EXISTS session_integrity_events (
    id              UUID        NOT NULL DEFAULT gen_random_uuid(),
    session_id      UUID        NOT NULL REFERENCES assessment_sessions(id) ON DELETE CASCADE,

    event_type      VARCHAR(30) NOT NULL,
    severity        VARCHAR(10) NOT NULL DEFAULT 'LOW',  -- LOW, MEDIUM, HIGH
    occurred_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    question_index  SMALLINT,
    metadata        JSONB,                               -- Event-specific payload

    CONSTRAINT pk_session_integrity_events PRIMARY KEY (id),
    CONSTRAINT chk_event_type CHECK (event_type IN (
        'TAB_SWITCH', 'WINDOW_BLUR', 'COPY_PASTE_ATTEMPT', 'KEYBOARD_SHORTCUT',
        'FULLSCREEN_EXIT', 'DEVTOOLS_OPEN', 'MULTIPLE_FACES_DETECTED',
        'NO_FACE_DETECTED', 'PHONE_DETECTED', 'GAZE_AWAY', 'RAPID_ANSWER_CHANGE'
    )),
    CONSTRAINT chk_severity CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH'))
);

CREATE INDEX IF NOT EXISTS idx_integrity_session   ON session_integrity_events (session_id);
CREATE INDEX IF NOT EXISTS idx_integrity_type      ON session_integrity_events (event_type);
CREATE INDEX IF NOT EXISTS idx_integrity_occurred  ON session_integrity_events (occurred_at DESC);

-- ── Assessment Results Table ─────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS assessment_results (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    session_id          UUID        NOT NULL REFERENCES assessment_sessions(id) ON DELETE CASCADE,
    candidate_id        UUID        NOT NULL REFERENCES candidate_profiles(id) ON DELETE CASCADE,
    assessment_id       UUID        NOT NULL REFERENCES assessments(id) ON DELETE CASCADE,

    -- Scores
    raw_score           SMALLINT    NOT NULL DEFAULT 0,  -- Total points earned
    max_score           SMALLINT    NOT NULL DEFAULT 0,  -- Total possible points
    percentage_score    NUMERIC(5, 2) NOT NULL DEFAULT 0, -- 0.00–100.00
    passed              BOOLEAN     NOT NULL DEFAULT FALSE,

    -- Breakdown
    mcq_score           SMALLINT    DEFAULT 0,
    scenario_score      SMALLINT    DEFAULT 0,
    technical_score     SMALLINT    DEFAULT 0,
    behavioral_score    SMALLINT    DEFAULT 0,
    video_score         SMALLINT    DEFAULT 0,

    -- Question Stats
    total_questions     SMALLINT    NOT NULL DEFAULT 0,
    answered_questions  SMALLINT    NOT NULL DEFAULT 0,
    correct_answers     SMALLINT    NOT NULL DEFAULT 0,

    -- Timing
    time_taken_seconds  INTEGER     NOT NULL DEFAULT 0,

    -- Integrity
    integrity_violations SMALLINT   NOT NULL DEFAULT 0,
    integrity_score     NUMERIC(5, 2) DEFAULT 100.00,    -- Decreases per violation
    flagged             BOOLEAN     NOT NULL DEFAULT FALSE,

    -- AI Analysis
    ai_competency_report JSONB,                          -- Detailed AI-generated analysis
    ai_evaluated        BOOLEAN     NOT NULL DEFAULT FALSE,

    -- Recruiter visibility
    released_to_recruiter BOOLEAN   NOT NULL DEFAULT FALSE,
    released_at         TIMESTAMPTZ,

    -- Audit (BaseEntity)
    version             BIGINT      NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted_at          TIMESTAMPTZ,

    CONSTRAINT pk_assessment_results PRIMARY KEY (id),
    CONSTRAINT uq_session_result UNIQUE (session_id),
    CONSTRAINT chk_percentage CHECK (percentage_score BETWEEN 0 AND 100),
    CONSTRAINT chk_integrity_score CHECK (integrity_score BETWEEN 0 AND 100)
);

CREATE INDEX IF NOT EXISTS idx_results_candidate    ON assessment_results (candidate_id);
CREATE INDEX IF NOT EXISTS idx_results_assessment   ON assessment_results (assessment_id);
CREATE INDEX IF NOT EXISTS idx_results_passed       ON assessment_results (passed)      WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_results_flagged      ON assessment_results (flagged)     WHERE flagged = TRUE;

CREATE TRIGGER trg_assessment_results_updated_at
    BEFORE UPDATE ON assessment_results
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

COMMENT ON TABLE assessments             IS 'Assessment definitions — configures questions, timing, and anti-cheat settings.';
COMMENT ON TABLE questions               IS 'Individual assessment questions (MCQ, scenario, technical, behavioral, video).';
COMMENT ON TABLE question_options        IS 'Answer options for MCQ and scenario questions.';
COMMENT ON TABLE assessment_invitations  IS 'Recruiter-to-candidate assessment invitations with secure one-time tokens.';
COMMENT ON TABLE assessment_sessions     IS 'Live session state for a candidate taking an assessment — tracks timing, integrity, and auto-save.';
COMMENT ON TABLE candidate_responses     IS 'Individual answers saved per question within a session.';
COMMENT ON TABLE video_responses         IS 'Cloudinary video uploads for video response questions.';
COMMENT ON TABLE session_integrity_events IS 'Granular log of anti-cheat events detected during a session.';
COMMENT ON TABLE assessment_results      IS 'Final computed result after session submission — scores, breakdown, AI analysis.';
