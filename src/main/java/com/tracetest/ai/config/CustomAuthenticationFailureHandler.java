package com.tracetest.ai.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Handles authentication failures by redirecting back to the landing page
 * with a friendly error message while preserving the currently active tab.
 */
@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {

        String loginType = request.getParameter("loginType");
        if (loginType == null || loginType.trim().isEmpty()) {
            loginType = "user";
        } else {
            loginType = loginType.trim().toLowerCase();
        }

        String errorMessage;
        if (exception instanceof DisabledException) {
            errorMessage = "This account has been deactivated. Please contact the administrator.";
        } else {
            errorMessage = "Invalid email or password. Please verify your credentials.";
        }

        String redirectUrl = "/?error=" + URLEncoder.encode(errorMessage, StandardCharsets.UTF_8) + "&tab=" + loginType;
        response.sendRedirect(redirectUrl);
    }
}
