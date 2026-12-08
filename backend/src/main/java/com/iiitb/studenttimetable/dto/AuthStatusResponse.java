package com.iiitb.studenttimetable.dto;

public record AuthStatusResponse(
        boolean googleOAuthConfigured,
        String message
) {
}
