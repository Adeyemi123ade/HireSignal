package com.hiresignal.common.util;

import lombok.experimental.UtilityClass;

import java.util.UUID;

/**
 * UUID utility for parsing and generating UUIDs safely across the platform.
 */
@UtilityClass
public class UuidUtil {

    /**
     * Parses a string to UUID, throwing {@link IllegalArgumentException} on invalid input.
     */
    public static UUID parse(String id) {
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid UUID format: " + id, ex);
        }
    }

    /**
     * Parses a string to UUID, returning {@code null} on invalid input.
     */
    public static UUID parseOrNull(String id) {
        if (id == null || id.isBlank()) return null;
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /**
     * Generates a new random UUID.
     */
    public static UUID generate() {
        return UUID.randomUUID();
    }

    /**
     * Returns the string representation of a UUID.
     */
    public static String toString(UUID uuid) {
        return uuid != null ? uuid.toString() : null;
    }
}
