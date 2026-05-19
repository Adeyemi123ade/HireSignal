package com.hiresignal.auth.domain;

/**
 * Platform-wide user roles for HireSignal.
 *
 * <p>Each role maps to a distinct user journey and access control scope:
 * <ul>
 *   <li>{@code CANDIDATE} — takes assessments, builds a trust profile, applies to jobs</li>
 *   <li>{@code RECRUITER} — posts jobs, discovers verified talent, manages hiring pipeline</li>
 *   <li>{@code ADMIN} — platform oversight, fraud monitoring, user management</li>
 * </ul>
 *
 * <p>Spring Security role strings use the {@code ROLE_} prefix convention.
 * The {@link #toSpringRole()} method returns the full prefixed string.
 */
public enum UserRole {

    CANDIDATE,
    RECRUITER,
    ADMIN;

    /**
     * Returns the Spring Security authority string (e.g., {@code "ROLE_CANDIDATE"}).
     */
    public String toSpringRole() {
        return "ROLE_" + this.name();
    }

    /**
     * Returns the display-friendly role name.
     */
    public String displayName() {
        return this.name().charAt(0) + this.name().substring(1).toLowerCase();
    }
}
