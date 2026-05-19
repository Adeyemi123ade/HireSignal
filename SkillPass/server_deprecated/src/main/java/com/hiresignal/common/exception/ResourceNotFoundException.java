package com.hiresignal.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a requested resource cannot be found (maps to HTTP 404).
 *
 * <p>Usage example:
 * <pre>{@code
 *   throw new ResourceNotFoundException("Candidate", candidateId);
 * }</pre>
 */
public class ResourceNotFoundException extends HireSignalException {

    public ResourceNotFoundException(String resource, Object identifier) {
        super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND",
                "%s not found with identifier: %s".formatted(resource, identifier));
    }

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", message);
    }
}
