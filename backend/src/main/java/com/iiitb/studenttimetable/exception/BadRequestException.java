package com.iiitb.studenttimetable.exception;

/**
 * Thrown for invalid client input or domain rule violations mapped to HTTP 400.
 */
public class BadRequestException extends RuntimeException {

    private final String errorCode;

    public BadRequestException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
