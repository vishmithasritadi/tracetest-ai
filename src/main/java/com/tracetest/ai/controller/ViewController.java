package com.tracetest.ai.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller mapping clean URL routes to HTML page views in static resources
 * and redirecting already-authenticated visitors to their role workspace.
 */
@Controller
public class ViewController {

    @GetMapping("/")
    public String index(Authentication authentication) {
        return resolveAuthenticatedRedirect(authentication, "forward:/index.html");
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        return resolveAuthenticatedRedirect(authentication, "forward:/index.html");
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "forward:/dashboard.html";
    }

    @GetMapping("/admin")
    public String admin() {
        return "forward:/admin.html";
    }

    @GetMapping("/author")
    public String author() {
        return "forward:/author.html";
    }

    private String resolveAuthenticatedRedirect(Authentication authentication, String defaultView) {
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            return defaultView;
        }

        boolean isAdmin = hasRole(authentication, "ROLE_ADMIN");
        boolean isAuthor = hasRole(authentication, "ROLE_AUTHOR");

        if (isAdmin) {
            return "redirect:/admin";
        }
        if (isAuthor) {
            return "redirect:/author";
        }
        return "redirect:/dashboard";
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role::equals);
    }
}
