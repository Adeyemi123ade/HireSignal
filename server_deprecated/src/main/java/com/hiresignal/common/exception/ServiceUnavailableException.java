package com.hiresignal.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a service dependency (AI, email, payment) is temporarily unavailable.
 * Maps to HTTP 503 Service Unavailable.
 */
public class ServiceUnavailableException extends HireSignalException {

    public ServiceUnavailableException(String serviceName) {
        super(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE",
                "The '%s' service is temporarily unavailable. Please try again later.".formatted(serviceName));
    }

    public ServiceUnavailableException(String errorCode, String message) {
        super(HttpStatus.SERVICE_UNAVAILABLE, errorCode, message);
    }
}
