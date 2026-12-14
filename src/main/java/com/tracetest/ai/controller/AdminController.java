package com.tracetest.ai.controller;

import com.tracetest.ai.dto.UserResponseDto;
import com.tracetest.ai.entity.Role;
import com.tracetest.ai.repository.UserRepository;
import com.tracetest.ai.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Administrator operations.
 * Protected by Spring Security: requires ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AdminController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    /**
     * GET /api/admin/users
     * Retrieve all registered users.
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }

    /**
     * PUT /api/admin/users/{id}/toggle-status
     * Enable or deactivate a user account.
     */
    @PutMapping("/users/{id}/toggle-status")
    public ResponseEntity<UserResponseDto> toggleUserStatus(@PathVariable Long id) {
        return ResponseEntity.ok(authService.toggleUserStatus(id));
    }

    /**
     * GET /api/admin/stats
     * Retrieve administrative user account metrics.
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getAdminStats() {
        long totalUsers = userRepository.count();
        long adminCount = userRepository.countByRole(Role.ROLE_ADMIN);
        long authorCount = userRepository.countByRole(Role.ROLE_AUTHOR);
        long userCount = userRepository.countByRole(Role.ROLE_USER);

        return ResponseEntity.ok(Map.of(
                "totalUsers", totalUsers,
                "adminCount", adminCount,
                "authorCount", authorCount,
                "userCount", userCount
        ));
    }
}
