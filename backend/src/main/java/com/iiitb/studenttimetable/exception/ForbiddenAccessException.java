package com.iiitb.studenttimetable.exception;

/**
 * Thrown when an authenticated user attempts an action outside their RBAC or ownership boundary (HTTP 403).
 */
public class ForbiddenAccessException extends RuntimeException {

    private final String errorCode;

    public ForbiddenAccessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
