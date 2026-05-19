package com.hiresignal.candidate.domain;

/**
 * Supported government-issued identity document types for KYC verification.
 */
public enum GovernmentIdType {
    PASSPORT,
    NATIONAL_ID,
    DRIVERS_LICENSE,
    RESIDENCE_PERMIT,
    VOTER_ID;

    /** @return a user-friendly display name. */
    public String displayName() {
        return switch (this) {
            case PASSPORT          -> "Passport";
            case NATIONAL_ID       -> "National Identity Card";
            case DRIVERS_LICENSE   -> "Driver's License";
            case RESIDENCE_PERMIT  -> "Residence Permit";
            case VOTER_ID          -> "Voter Identification Card";
        };
    }
}
