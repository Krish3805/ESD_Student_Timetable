package com.iiitb.studenttimetable.security;

import com.iiitb.studenttimetable.entity.UserAccount;
import com.iiitb.studenttimetable.repository.UserAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Optional;

/**
 * Resolves Google OAuth user against provisioned UserAccount RBAC records, mints a JWT, and redirects to the SPA.
 */
@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserAccountRepository userAccountRepository;
    private final JwtService jwtService;
    private final String frontendUrl;

    public OAuth2LoginSuccessHandler(
            UserAccountRepository userAccountRepository,
            JwtService jwtService,
            @Value("${app.frontend-url}") String frontendUrl
    ) {
        this.userAccountRepository = userAccountRepository;
        this.jwtService = jwtService;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        Object emailVerifiedAttr = oauthUser.getAttribute("email_verified");
        boolean emailVerified = emailVerifiedAttr == null || Boolean.TRUE.equals(emailVerifiedAttr)
                || "true".equalsIgnoreCase(String.valueOf(emailVerifiedAttr));

        clearSession(request);

        if (email == null || email.isBlank() || !emailVerified) {
            redirectError(response, "EMAIL_NOT_VERIFIED");
            return;
        }

        Optional<UserAccount> accountOpt = userAccountRepository.findByEmailIgnoreCaseWithStudent(email.trim());
        if (accountOpt.isEmpty()) {
            redirectError(response, "UNREGISTERED_EMAIL", email.trim());
            return;
        }

        UserAccount account = accountOpt.get();
        if (!account.isActive()) {
            redirectError(response, "ACCOUNT_DISABLED", account.getEmail());
            return;
        }

        if (account.getRole() == Role.STUDENT && account.getStudent() == null) {
            redirectError(response, "STUDENT_PROFILE_MISSING", account.getEmail());
            return;
        }

        account.setLastLoginAt(Instant.now());
        userAccountRepository.save(account);

        String jwt = jwtService.generateToken(account);
        String target = frontendUrl + "/oauth/callback#token=" + URLEncoder.encode(jwt, StandardCharsets.UTF_8);
        response.sendRedirect(target);
    }

    private void redirectError(HttpServletResponse response, String code) throws IOException {
        redirectError(response, code, null);
    }

    private void redirectError(HttpServletResponse response, String code, String email) throws IOException {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(frontendUrl + "/login")
                .queryParam("error", code);
        if (email != null && !email.isBlank()) {
            builder.queryParam("email", email);
        }
        response.sendRedirect(builder.encode(StandardCharsets.UTF_8).build().toUriString());
    }

    private void clearSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
