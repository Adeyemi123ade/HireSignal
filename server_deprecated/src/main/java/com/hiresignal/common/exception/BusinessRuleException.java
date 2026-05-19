package com.hiresignal.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a business rule is violated (maps to HTTP 422 Unprocessable Entity).
 *
 * <p>Use for domain logic violations that are distinct from input validation failures.
 * Examples: attempting to submit an already-completed assessment, applying to a closed job.
 */
public class BusinessRuleException extends HireSignalException {

    public BusinessRuleException(String message) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "BUSINESS_RULE_VIOLATION", message);
    }

    public BusinessRuleException(String errorCode, String message) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, errorCode, message);
    }
}
