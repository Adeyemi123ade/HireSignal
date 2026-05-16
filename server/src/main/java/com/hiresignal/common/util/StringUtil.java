package com.hiresignal.common.util;

import lombok.experimental.UtilityClass;

import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * String utility for common text normalization and validation operations
 * used across HireSignal domain logic.
 */
@UtilityClass
public class StringUtil {

    private static final Pattern NON_ALPHANUMERIC_SLUG   = Pattern.compile("[^a-z0-9\\-]");
    private static final Pattern MULTI_DASH              = Pattern.compile("-{2,}");
    private static final Pattern LEADING_TRAILING_DASH   = Pattern.compile("(^-|-$)");
    private static final Pattern WHITESPACE              = Pattern.compile("\\s+");
    private static final Pattern EMAIL_PATTERN           = Pattern.compile(
            "^[a-zA-Z0-9_+&*\\-]+(?:\\.[a-zA-Z0-9_+&*\\-]+)*@(?:[a-zA-Z0-9\\-]+\\.)+[a-zA-Z]{2,}$");

    /**
     * Converts a string to a URL-safe slug.
     * Example: "Backend Engineering 101" → "backend-engineering-101"
     */
    public static String toSlug(String input) {
        if (isBlank(input)) return "";

        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");

        return LEADING_TRAILING_DASH.matcher(
                MULTI_DASH.matcher(
                        NON_ALPHANUMERIC_SLUG.matcher(
                                WHITESPACE.matcher(normalized.toLowerCase()).replaceAll("-")
                        ).replaceAll("")
                ).replaceAll("-")
        ).replaceAll("");
    }

    /**
     * Capitalizes the first letter of each word (title case).
     * Example: "hello world" → "Hello World"
     */
    public static String toTitleCase(String input) {
        if (isBlank(input)) return input;
        String[] words = input.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                if (!sb.isEmpty()) sb.append(' ');
                sb.append(Character.toUpperCase(word.charAt(0)));
                sb.append(word.substring(1).toLowerCase());
            }
        }
        return sb.toString();
    }

    /**
     * Truncates a string to the given max length, appending "..." if truncated.
     */
    public static String truncate(String input, int maxLength) {
        if (isBlank(input) || input.length() <= maxLength) return input;
        return input.substring(0, Math.max(0, maxLength - 3)) + "...";
    }

    /**
     * Masks a string, revealing only the first N and last N characters.
     * Used for partially obscuring sensitive data in logs.
     * Example: maskMiddle("john.doe@email.com", 3, 4) → "joh*******com"
     */
    public static String maskMiddle(String input, int revealStart, int revealEnd) {
        if (isBlank(input) || input.length() <= revealStart + revealEnd) return "***";
        return input.substring(0, revealStart)
                + "*".repeat(input.length() - revealStart - revealEnd)
                + input.substring(input.length() - revealEnd);
    }

    /**
     * Safely trims and lowercases an email address.
     */
    public static String normalizeEmail(String email) {
        return isBlank(email) ? null : email.trim().toLowerCase();
    }

    /**
     * Validates an email address format using a regex pattern.
     */
    public static boolean isValidEmail(String email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Returns {@code true} if the string is null, empty, or whitespace only.
     */
    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    /**
     * Returns {@code true} if the string has meaningful content.
     */
    public static boolean isNotBlank(String s) {
        return !isBlank(s);
    }

    /**
     * Masks a phone number: "+44 07700 900000" → "+44 **** 000"
     */
    public static String maskPhone(String phone) {
        if (isBlank(phone) || phone.length() < 6) return "***";
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 3);
    }

    /**
     * Removes all whitespace from a string.
     */
    public static String stripWhitespace(String input) {
        return isBlank(input) ? "" : WHITESPACE.matcher(input).replaceAll("");
    }
}
