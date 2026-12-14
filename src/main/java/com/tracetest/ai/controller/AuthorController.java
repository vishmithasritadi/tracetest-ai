package com.tracetest.ai.controller;

import com.tracetest.ai.dto.DashboardStatsDto;
import com.tracetest.ai.entity.User;
import com.tracetest.ai.repository.UserRepository;
import com.tracetest.ai.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Author operations.
 * Protected by Spring Security: requires ROLE_AUTHOR or ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/author")
@PreAuthorize("hasAnyRole('AUTHOR', 'ADMIN')")
public class AuthorController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    public AuthorController(DashboardService dashboardService, UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.userRepository = userRepository;
    }

    /**
     * GET /api/author/overview
     * Project overview, authenticated author profile from DB, documentation links, and live statistics.
     */
    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getAuthorOverview(Authentication authentication) {
        DashboardStatsDto stats = dashboardService.getDashboardStats();

        String email = (authentication != null) ? authentication.getName() : "";
        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);
        String authorName = (user != null) ? user.getFullName() : email;

        Map<String, Object> projectDetails = Map.of(
                "title", "TraceTest AI",
                "tagline", "Software Testing & Quality Assurance Management Platform",
                "author", authorName,
                "authorEmail", email,
                "role", (user != null) ? user.getRole().name() : "ROLE_AUTHOR",
                "stackSummary", "Java 21 | Spring Boot 3.4.3 | Spring Security | MySQL"
        );

        List<Map<String, String>> architectureHighlights = List.of(
                Map.of("topic", "4-Tier Layered Architecture", "detail", "Strict separation across Controller, Service, Repository, and Entity layers ensuring high cohesion and loose coupling."),
                Map.of("topic", "Role-Based Access Control", "detail", "BCrypt hashing, server-side sessions, CSRF protection, and backend role verification protecting Admin, Author, and User workspaces."),
                Map.of("topic", "Audit Trail & Execution Tracking", "detail", "Historical execution logs with tester attribution preserving full test run auditability."),
                Map.of("topic", "Database-Driven Defect Triage", "detail", "Integrated bug lifecycle management linked to test cases with automatic resolution timestamps.")
        );

        List<Map<String, String>> docLinks = List.of(
                Map.of("label", "Open Live QA Dashboard", "target", "/dashboard"),
                Map.of("label", "Dashboard Metrics JSON", "target", "/api/dashboard/stats"),
                Map.of("label", "Executive QA Summary JSON", "target", "/api/reports/summary")
        );

        return ResponseEntity.ok(Map.of(
                "project", projectDetails,
                "stats", stats,
                "architectureHighlights", architectureHighlights,
                "documentationLinks", docLinks
        ));
    }
}
