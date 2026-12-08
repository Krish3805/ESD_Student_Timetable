package com.iiitb.studenttimetable.security;

/**
 * RBAC roles enforced across Google OAuth login, JWT claims, and REST endpoints.
 */
public enum Role {
    ADMIN,
    STUDENT
}
