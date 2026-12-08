package com.iiitb.studenttimetable.service;

import com.iiitb.studenttimetable.dto.AuthStatusResponse;
import com.iiitb.studenttimetable.dto.UserProfileResponse;
import com.iiitb.studenttimetable.entity.UserAccount;
import com.iiitb.studenttimetable.exception.ForbiddenAccessException;
import com.iiitb.studenttimetable.exception.ResourceNotFoundException;
import com.iiitb.studenttimetable.mapper.StudentTimetableMapper;
import com.iiitb.studenttimetable.repository.UserAccountRepository;
import com.iiitb.studenttimetable.security.AuthenticatedUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Resolves OAuth configuration status and active RBAC user profile details.
 */
@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final StudentTimetableMapper mapper;
    private final String googleClientId;
    private final String googleClientSecret;

    public AuthService(
            UserAccountRepository userAccountRepository,
            StudentTimetableMapper mapper,
            @Value("${spring.security.oauth2.client.registration.google.client-id:}") String googleClientId,
            @Value("${spring.security.oauth2.client.registration.google.client-secret:}") String googleClientSecret
    ) {
        this.userAccountRepository = userAccountRepository;
        this.mapper = mapper;
        this.googleClientId = googleClientId;
        this.googleClientSecret = googleClientSecret;
    }

    public AuthStatusResponse getAuthStatus() {
        boolean configured = isConfigured(googleClientId) && isConfigured(googleClientSecret);
        String msg = configured
                ? "Google OAuth2 client is configured and ready."
                : "Google OAuth2 credentials are not configured. Set GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET in .env.";
        return new AuthStatusResponse(configured, msg);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(AuthenticatedUser principal) {
        if (principal == null) {
            throw new ForbiddenAccessException("UNAUTHORIZED", "Authentication required.");
        }
        UserAccount user = userAccountRepository.findByEmailIgnoreCaseWithStudent(principal.email())
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "Authenticated user account no longer exists."));
        if (!user.isActive()) {
            throw new ForbiddenAccessException("ACCOUNT_DISABLED", "Your user account has been disabled by an administrator.");
        }
        return mapper.toUserProfile(user);
    }

    private boolean isConfigured(String value) {
        return value != null
                && !value.isBlank()
                && !value.startsWith("placeholder")
                && !value.startsWith("your-");
    }
}
