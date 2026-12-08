package com.iiitb.studenttimetable.exception;

/**
 * Thrown when a write operation violates uniqueness, capacity, or timetable clash constraints (HTTP 409).
 */
public class ConflictException extends RuntimeException {

    private final String errorCode;

    public ConflictException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
