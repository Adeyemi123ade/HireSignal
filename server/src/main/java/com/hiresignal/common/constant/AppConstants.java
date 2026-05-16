package com.hiresignal.common.constant;

/**
 * Application-wide string constants for HireSignal.
 *
 * <p>Centralizing magic strings prevents typos and simplifies refactoring.
 * Group constants by domain area for discoverability.
 */
public final class AppConstants {

    private AppConstants() {} // Utility class — no instantiation

    // ── API Versioning ────────────────────────────────────────────────────────
    public static final String API_V1 = "/v1";

    // ── User Roles ────────────────────────────────────────────────────────────
    public static final String ROLE_CANDIDATE = "ROLE_CANDIDATE";
    public static final String ROLE_RECRUITER = "ROLE_RECRUITER";
    public static final String ROLE_ADMIN     = "ROLE_ADMIN";

    // ── JWT Claims ────────────────────────────────────────────────────────────
    public static final String JWT_CLAIM_ROLE       = "role";
    public static final String JWT_CLAIM_USER_ID    = "userId";
    public static final String JWT_CLAIM_EMAIL      = "email";
    public static final String JWT_CLAIM_TOKEN_TYPE = "tokenType";
    public static final String JWT_TYPE_ACCESS      = "ACCESS";
    public static final String JWT_TYPE_REFRESH     = "REFRESH";

    // ── Cloudinary Folders ────────────────────────────────────────────────────
    public static final String CLOUDINARY_FOLDER_AVATARS      = "hiresignal/avatars";
    public static final String CLOUDINARY_FOLDER_DOCUMENTS    = "hiresignal/documents";
    public static final String CLOUDINARY_FOLDER_CERTIFICATES = "hiresignal/certificates";
    public static final String CLOUDINARY_FOLDER_VIDEOS       = "hiresignal/videos";
    public static final String CLOUDINARY_FOLDER_LOGOS        = "hiresignal/logos";

    // ── Redis Key Prefixes ────────────────────────────────────────────────────
    public static final String REDIS_PREFIX              = "hiresignal:";
    public static final String REDIS_SESSION_PREFIX      = "hiresignal:session:";
    public static final String REDIS_BLACKLIST_PREFIX    = "hiresignal:session:blacklist:";
    public static final String REDIS_EMAIL_TOKEN_PREFIX  = "hiresignal:email:token:";
    public static final String REDIS_RESET_TOKEN_PREFIX  = "hiresignal:password:reset:";
    public static final String REDIS_RATE_LIMIT_PREFIX   = "hiresignal:ratelimit:";
    public static final String REDIS_CACHE_PREFIX        = "hiresignal:cache:";

    // ── Pagination Defaults ───────────────────────────────────────────────────
    public static final int DEFAULT_PAGE      = 0;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE     = 100;

    // ── File Upload Limits ────────────────────────────────────────────────────
    public static final long MAX_AVATAR_SIZE_BYTES      = 5 * 1024 * 1024;   // 5 MB
    public static final long MAX_DOCUMENT_SIZE_BYTES    = 10 * 1024 * 1024;  // 10 MB
    public static final long MAX_VIDEO_SIZE_BYTES       = 500 * 1024 * 1024; // 500 MB

    // ── Token Expiry ──────────────────────────────────────────────────────────
    public static final long EMAIL_TOKEN_TTL_SECONDS    = 24 * 60 * 60;  // 24 hours
    public static final long PASSWORD_RESET_TTL_SECONDS = 15 * 60;       // 15 minutes
    public static final long OTP_TTL_SECONDS            = 10 * 60;       // 10 minutes

    // ── Trust Score ───────────────────────────────────────────────────────────
    public static final int TRUST_SCORE_MIN = 0;
    public static final int TRUST_SCORE_MAX = 100;

    // ── Assessment ────────────────────────────────────────────────────────────
    public static final int ASSESSMENT_DEFAULT_DURATION_MINUTES = 60;
    public static final int ASSESSMENT_QUESTION_COUNT_DEFAULT   = 20;
    public static final int ASSESSMENT_MAX_ATTEMPTS             = 3;

    // ── Masking ───────────────────────────────────────────────────────────────
    public static final String MASKED_VALUE = "***";
}
