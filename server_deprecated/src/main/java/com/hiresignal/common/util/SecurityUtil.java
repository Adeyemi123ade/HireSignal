package com.hiresignal.common.util;

import lombok.experimental.UtilityClass;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Security utility for generating cryptographically safe tokens and codes.
 */
@UtilityClass
public class SecurityUtil {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * Generates a URL-safe base64 random token of the specified byte length.
     * Recommended: 32 bytes = 256-bit entropy.
     */
    public static String generateToken(int byteLength) {
        byte[] bytes = new byte[byteLength];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Generates a standard 32-byte (256-bit) secure random token.
     */
    public static String generateToken() {
        return generateToken(32);
    }

    /**
     * Generates a numeric OTP code of the specified digit length.
     */
    public static String generateOtp(int digits) {
        int bound = (int) Math.pow(10, digits);
        int otp   = SECURE_RANDOM.nextInt(bound);
        return String.format("%0" + digits + "d", otp);
    }

    /**
     * Generates a 6-digit OTP.
     */
    public static String generateOtp() {
        return generateOtp(6);
    }

    /**
     * Sanitizes a string to be safe for use as a slug (URL-safe identifier).
     */
    public static String toSlug(String input) {
        if (input == null) return null;
        return input.toLowerCase()
                .replaceAll("[^a-z0-9\\-]", "-")
                .replaceAll("-{2,}", "-")
                .replaceAll("^-|-$", "");
    }
}
