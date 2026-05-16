package com.hiresignal.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a resource or state conflict is detected (maps to HTTP 409).
 *
 * <p>Common scenarios:
 * <ul>
 *   <li>Duplicate email registration</li>
 *   <li>Duplicate job application</li>
 *   <li>Assessment already submitted</li>
 * </ul>
 */
public class ConflictException extends HireSignalException {

    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, "CONFLICT", message);
    }

    public ConflictException(String errorCode, String message) {
        super(HttpStatus.CONFLICT, errorCode, message);
    }
}
