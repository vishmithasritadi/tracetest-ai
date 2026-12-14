package com.tracetest.ai.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Handles role-based post-login redirection and tab-role verification.
 * 
 * Security Rule:
 * If an account attempts to log in via a tab requiring a privilege it lacks
 * (e.g. a standard USER logging in through the Admin or Author tab),
 * the session is immediately invalidated, SecurityContext is cleared,
 * and a role mismatch error is shown. Under no circumstances are privileges
 * elevated based on the selected login tab.
 */
@Component
public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(RoleBasedAuthenticationSuccessHandler.class);

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        String loginType = request.getParameter("loginType");
        if (loginType == null) {
            loginType = "USER";
        }
        loginType = loginType.trim().toUpperCase();

        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);

        boolean isAuthor = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_AUTHOR"::equals);

        boolean isUser = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_USER"::equals);

        log.info("User '{}' authenticated. Selected login tab: '{}'. Verified roles: admin={}, author={}, user={}",
                authentication.getName(), loginType, isAdmin, isAuthor, isUser);

        // 1. ADMIN TAB VERIFICATION
        if ("ADMIN".equals(loginType)) {
            if (!isAdmin) {
                log.warn("Access Denied: User '{}' attempted Admin login without ROLE_ADMIN", authentication.getName());
                // Invalidate session immediately - never grant admin access
                request.getSession().invalidate();
                SecurityContextHolder.clearContext();
                response.sendRedirect("/?error=" + URLEncoder.encode("Access Denied: This account does not possess Administrator privileges. Please use the appropriate login tab.", StandardCharsets.UTF_8) + "&tab=admin");
                return;
            }
            log.info("Admin login verified for '{}'. Redirecting to /admin", authentication.getName());
            response.sendRedirect("/admin");
            return;
        }

        // 2. AUTHOR TAB VERIFICATION
        if ("AUTHOR".equals(loginType)) {
            if (!isAuthor && !isAdmin) {
                log.warn("Access Denied: User '{}' attempted Author login without ROLE_AUTHOR", authentication.getName());
                // Invalidate session immediately - never grant author access
                request.getSession().invalidate();
                SecurityContextHolder.clearContext();
                response.sendRedirect("/?error=" + URLEncoder.encode("Access Denied: This account is not authorized as an Author. Please use the appropriate login tab.", StandardCharsets.UTF_8) + "&tab=author");
                return;
            }
            log.info("Author login verified for '{}'. Redirecting to /author", authentication.getName());
            response.sendRedirect("/author");
            return;
        }

        // 3. USER TAB (OR DEFAULT)
        if (isAdmin) {
            response.sendRedirect("/admin");
        } else if (isAuthor) {
            response.sendRedirect("/author");
        } else {
            response.sendRedirect("/dashboard");
        }
    }
}
