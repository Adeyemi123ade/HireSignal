package com.hiresignal.common.util;

import lombok.experimental.UtilityClass;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Date/time utility for consistent temporal operations across HireSignal.
 */
@UtilityClass
public class DateUtil {

    public static final DateTimeFormatter ISO_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    public static final DateTimeFormatter ISO_DATETIME_FORMATTER = DateTimeFormatter.ISO_INSTANT;

    /**
     * Returns the current UTC instant.
     */
    public static Instant nowUtc() {
        return Instant.now();
    }

    /**
     * Formats an Instant to ISO-8601 UTC string.
     */
    public static String format(Instant instant) {
        return instant != null ? ISO_DATETIME_FORMATTER.format(instant) : null;
    }

    /**
     * Formats a LocalDate to ISO-8601 date string.
     */
    public static String format(LocalDate date) {
        return date != null ? ISO_DATE_FORMATTER.format(date) : null;
    }

    /**
     * Converts a LocalDate to an Instant (start of day, UTC).
     */
    public static Instant toInstant(LocalDate date) {
        return date != null ? date.atStartOfDay().toInstant(ZoneOffset.UTC) : null;
    }

    /**
     * Checks if an instant is in the future.
     */
    public static boolean isFuture(Instant instant) {
        return instant != null && instant.isAfter(Instant.now());
    }

    /**
     * Checks if an instant is in the past.
     */
    public static boolean isPast(Instant instant) {
        return instant != null && instant.isBefore(Instant.now());
    }
}
