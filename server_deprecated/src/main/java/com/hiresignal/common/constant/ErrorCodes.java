package com.hiresignal.common.constant;

/**
 * Centralized error code registry for all domain errors in HireSignal.
 *
 * <p>Using constants for error codes prevents typos across handler/exception code
 * and provides a single searchable reference for front-end engineers.
 *
 * <p>Naming convention: {@code <DOMAIN>_<DESCRIPTION>}
 */
public final class ErrorCodes {

    private ErrorCodes() {}

    // ── Generic ───────────────────────────────────────────────────────────────
    public static final String VALIDATION_FAILED        = "VALIDATION_FAILED";
    public static final String CONSTRAINT_VIOLATION     = "CONSTRAINT_VIOLATION";
    public static final String RESOURCE_NOT_FOUND       = "RESOURCE_NOT_FOUND";
    public static final String CONFLICT                 = "CONFLICT";
    public static final String BUSINESS_RULE_VIOLATION  = "BUSINESS_RULE_VIOLATION";
    public static final String INTERNAL_SERVER_ERROR    = "INTERNAL_SERVER_ERROR";
    public static final String SERVICE_UNAVAILABLE      = "SERVICE_UNAVAILABLE";
    public static final String REQUEST_TIMEOUT          = "REQUEST_TIMEOUT";
    public static final String RATE_LIMIT_EXCEEDED      = "RATE_LIMIT_EXCEEDED";
    public static final String DATA_INTEGRITY_VIOLATION = "DATA_INTEGRITY_VIOLATION";
    public static final String METHOD_NOT_ALLOWED       = "METHOD_NOT_ALLOWED";
    public static final String ENDPOINT_NOT_FOUND       = "ENDPOINT_NOT_FOUND";
    public static final String MALFORMED_REQUEST        = "MALFORMED_REQUEST";
    public static final String TYPE_MISMATCH            = "TYPE_MISMATCH";

    // ── Authentication ────────────────────────────────────────────────────────
    public static final String UNAUTHORIZED             = "UNAUTHORIZED";
    public static final String INVALID_CREDENTIALS      = "INVALID_CREDENTIALS";
    public static final String TOKEN_EXPIRED            = "TOKEN_EXPIRED";
    public static final String INVALID_TOKEN            = "INVALID_TOKEN";
    public static final String TOKEN_BLACKLISTED        = "TOKEN_BLACKLISTED";
    public static final String EMAIL_NOT_VERIFIED       = "EMAIL_NOT_VERIFIED";
    public static final String ACCOUNT_RESTRICTED       = "ACCOUNT_RESTRICTED";
    public static final String ACCOUNT_DISABLED         = "ACCOUNT_DISABLED";
    public static final String ACCOUNT_LOCKED           = "ACCOUNT_LOCKED";

    // ── Authorization ─────────────────────────────────────────────────────────
    public static final String ACCESS_DENIED            = "ACCESS_DENIED";
    public static final String FORBIDDEN                = "FORBIDDEN";
    public static final String INSUFFICIENT_ROLE        = "INSUFFICIENT_ROLE";
    public static final String RESOURCE_OWNERSHIP       = "RESOURCE_OWNERSHIP";
    public static final String ADMIN_ONLY               = "ADMIN_ONLY";

    // ── User Domain ───────────────────────────────────────────────────────────
    public static final String USER_NOT_FOUND           = "USER_NOT_FOUND";
    public static final String USER_ALREADY_EXISTS      = "USER_ALREADY_EXISTS";
    public static final String EMAIL_ALREADY_REGISTERED = "EMAIL_ALREADY_REGISTERED";
    public static final String INVALID_EMAIL_TOKEN      = "INVALID_EMAIL_TOKEN";
    public static final String EMAIL_TOKEN_EXPIRED      = "EMAIL_TOKEN_EXPIRED";
    public static final String INVALID_RESET_TOKEN      = "INVALID_RESET_TOKEN";
    public static final String RESET_TOKEN_EXPIRED      = "RESET_TOKEN_EXPIRED";

    // ── Candidate Domain ──────────────────────────────────────────────────────
    public static final String CANDIDATE_NOT_FOUND      = "CANDIDATE_NOT_FOUND";
    public static final String CANDIDATE_NOT_VERIFIED   = "CANDIDATE_NOT_VERIFIED";
    public static final String PROFILE_INCOMPLETE       = "PROFILE_INCOMPLETE";

    // ── Recruiter Domain ──────────────────────────────────────────────────────
    public static final String RECRUITER_NOT_FOUND      = "RECRUITER_NOT_FOUND";
    public static final String COMPANY_NOT_VERIFIED     = "COMPANY_NOT_VERIFIED";

    // ── Assessment Domain ─────────────────────────────────────────────────────
    public static final String ASSESSMENT_NOT_FOUND     = "ASSESSMENT_NOT_FOUND";
    public static final String ASSESSMENT_ALREADY_SUBMITTED = "ASSESSMENT_ALREADY_SUBMITTED";
    public static final String ASSESSMENT_MAX_ATTEMPTS  = "ASSESSMENT_MAX_ATTEMPTS_REACHED";
    public static final String ASSESSMENT_NOT_ACTIVE    = "ASSESSMENT_NOT_ACTIVE";
    public static final String ASSESSMENT_EXPIRED       = "ASSESSMENT_EXPIRED";

    // ── Job Domain ────────────────────────────────────────────────────────────
    public static final String JOB_NOT_FOUND            = "JOB_NOT_FOUND";
    public static final String JOB_NOT_ACTIVE           = "JOB_NOT_ACTIVE";
    public static final String ALREADY_APPLIED          = "ALREADY_APPLIED";

    // ── File Upload ───────────────────────────────────────────────────────────
    public static final String FILE_EMPTY               = "FILE_EMPTY";
    public static final String FILE_TOO_LARGE           = "FILE_TOO_LARGE";
    public static final String FILE_TYPE_NOT_ALLOWED    = "FILE_TYPE_NOT_ALLOWED";
    public static final String CLOUDINARY_UPLOAD_FAILED = "CLOUDINARY_UPLOAD_FAILED";
    public static final String CLOUDINARY_DELETE_FAILED = "CLOUDINARY_DELETE_FAILED";

    // ── AI Domain ─────────────────────────────────────────────────────────────
    public static final String AI_GENERATION_FAILED     = "AI_GENERATION_FAILED";
    public static final String AI_EVALUATION_FAILED     = "AI_EVALUATION_FAILED";
    public static final String AI_TIMEOUT               = "AI_TIMEOUT";
}
