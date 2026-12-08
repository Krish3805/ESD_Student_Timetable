package com.iiitb.studenttimetable.dto;

import com.iiitb.studenttimetable.security.Role;

public record UserProfileResponse(
        Integer userId,
        String email,
        String fullName,
        Role role,
        boolean active,
        Integer studentId,
        String rollNumber,
        String domainLabel,
        String primarySpecialisation
) {
}
