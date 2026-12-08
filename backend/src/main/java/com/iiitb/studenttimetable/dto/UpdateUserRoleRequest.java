package com.iiitb.studenttimetable.dto;

import com.iiitb.studenttimetable.security.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
        @NotNull(message = "role is required (ADMIN or STUDENT).")
        Role role,

        @NotNull(message = "active flag is required.")
        Boolean active,

        Integer studentId
) {
}
