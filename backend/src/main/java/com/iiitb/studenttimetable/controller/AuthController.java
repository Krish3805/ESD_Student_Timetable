package com.iiitb.studenttimetable.controller;

import com.iiitb.studenttimetable.dto.AuthStatusResponse;
import com.iiitb.studenttimetable.dto.UserProfileResponse;
import com.iiitb.studenttimetable.security.AuthenticatedUser;
import com.iiitb.studenttimetable.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes OAuth configuration status and current user identity/role inspection endpoints.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/status")
    public ResponseEntity<AuthStatusResponse> getAuthStatus() {
        return ResponseEntity.ok(authService.getAuthStatus());
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getCurrentUser(@AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(authService.getCurrentUserProfile(principal));
    }
}
