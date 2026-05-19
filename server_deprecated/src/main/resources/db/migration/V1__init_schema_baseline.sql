-- ══════════════════════════════════════════════════════════════════════════════
-- HireSignal — Database Schema Baseline
-- Migration: V1__init_schema_baseline.sql
-- Author:    HireSignal Engineering
-- Purpose:   Establishes shared infrastructure extensions and conventions.
--            Individual domain schemas are added in subsequent migrations.
-- ══════════════════════════════════════════════════════════════════════════════

-- ── PostgreSQL Extensions ─────────────────────────────────────────────────────
-- pgcrypto: for gen_random_uuid() (UUID v4 generation)
-- pg_trgm:  for fuzzy full-text search on candidate names, skills, etc.
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- ── Shared Enums ──────────────────────────────────────────────────────────────

-- Platform user roles
CREATE TYPE user_role AS ENUM (
    'CANDIDATE',
    'RECRUITER',
    'ADMIN'
);

-- Verification status
CREATE TYPE verification_status AS ENUM (
    'PENDING',
    'IN_PROGRESS',
    'VERIFIED',
    'REJECTED',
    'EXPIRED'
);

-- ── Audit Function ────────────────────────────────────────────────────────────
-- Automatically sets updated_at on every row update.
-- Attached as a trigger on all domain tables.
CREATE OR REPLACE FUNCTION set_updated_at()
    RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- ══════════════════════════════════════════════════════════════════════════════
-- End of V1 baseline migration
-- Next: V2__users_and_auth_schema.sql
-- ══════════════════════════════════════════════════════════════════════════════
