package com.tracetest.ai.controller;

import com.tracetest.ai.dto.RegisterRequestDto;
import com.tracetest.ai.dto.UserProfileDto;
import com.tracetest.ai.dto.UserResponseDto;
import com.tracetest.ai.entity.Role;
import com.tracetest.ai.entity.User;
import com.tracetest.ai.repository.UserRepository;
import com.tracetest.ai.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

/**
 * REST Controller for authentication endpoints: public registration,
 * profile context query, and CSRF token retrieval.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    /**
     * POST /api/auth/register
     * Public user registration endpoint.
     * Enforces that all public registrations are assigned ROLE_USER only.
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody RegisterRequestDto dto) {
        UserResponseDto created = authService.registerUser(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * GET /api/auth/me
     * Returns details of currently authenticated user.
     */
    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = authentication.getName();
        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);

        String fullName = (user != null) ? user.getFullName() : email;
        Role role = (user != null) ? user.getRole() : Role.ROLE_USER;

        UserProfileDto profile = new UserProfileDto(email, fullName, role);
        return ResponseEntity.ok(profile);
    }

    /**
     * GET /api/auth/csrf
     * Exposes CSRF token for JavaScript fetch clients.
     */
    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> getCsrfToken(HttpServletRequest request) {
        CsrfToken csrf = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrf != null) {
            return ResponseEntity.ok(Map.of(
                    "token", csrf.getToken(),
                    "headerName", csrf.getHeaderName(),
                    "parameterName", csrf.getParameterName()
            ));
        }
        return ResponseEntity.ok(Collections.emptyMap());
    }
}
