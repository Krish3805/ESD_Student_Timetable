package com.iiitb.studenttimetable.exception;

/**
 * Thrown when a requested entity does not exist (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {

    private final String errorCode;

    public ResourceNotFoundException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
