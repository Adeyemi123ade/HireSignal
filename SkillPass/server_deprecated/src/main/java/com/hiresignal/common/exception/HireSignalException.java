package com.hiresignal.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base exception for all HireSignal domain and application exceptions.
 *
 * <p>Subclass this for specific business error scenarios.
 * The {@code errorCode} enables client-side programmatic handling without parsing messages.
 */
@Getter
public class HireSignalException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public HireSignalException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HireSignalException(HttpStatus status, String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.errorCode = errorCode;
    }
}
