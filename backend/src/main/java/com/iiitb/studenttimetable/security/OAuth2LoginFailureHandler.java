package com.iiitb.studenttimetable.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Redirects OAuth2 handshake failures cleanly back to the login screen with a descriptive error code.
 */
@Component
public class OAuth2LoginFailureHandler implements AuthenticationFailureHandler {

    private final String frontendUrl;

    public OAuth2LoginFailureHandler(@Value("${app.frontend-url}") String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException {
        String message = exception.getMessage() != null ? exception.getMessage() : "Google login failed.";
        String errorCode = message.contains("invalid_client") || message.contains("placeholder")
                ? "OAUTH_NOT_CONFIGURED"
                : "OAUTH_FAILURE";

        String target = UriComponentsBuilder.fromUriString(frontendUrl + "/login")
                .queryParam("error", errorCode)
                .encode(StandardCharsets.UTF_8)
                .build()
                .toUriString();
        response.sendRedirect(target);
    }
}
