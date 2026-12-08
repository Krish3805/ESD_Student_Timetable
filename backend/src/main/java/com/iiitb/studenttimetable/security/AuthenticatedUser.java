package com.iiitb.studenttimetable.security;

/**
 * Authenticated principal extracted from a verified JWT and live UserAccount row.
 */
public record AuthenticatedUser(
        Integer userId,
        String email,
        String fullName,
        Role role,
        Integer studentId
) {
}
