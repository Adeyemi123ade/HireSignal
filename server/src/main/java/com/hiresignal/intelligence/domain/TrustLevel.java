package com.hiresignal.intelligence.domain;

/**
 * Trust levels indicating the degree of verification and reliability.
 */
public enum TrustLevel {
    /** No identity or assessment signals collected. */
    NONE,
    /** Basic profile completed but unverified. */
    BASIC,
    /** Identity verified via government ID. */
    VERIFIED,
    /** Multiple consistent assessment passes with high integrity. */
    TRUSTED,
    /** Long history of high performance and verified identity. */
    ELITE
}
