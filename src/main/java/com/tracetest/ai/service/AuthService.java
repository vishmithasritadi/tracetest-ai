package com.tracetest.ai.service;

import com.tracetest.ai.dto.RegisterRequestDto;
import com.tracetest.ai.dto.UserResponseDto;
import com.tracetest.ai.entity.Role;
import com.tracetest.ai.entity.User;
import com.tracetest.ai.exception.ResourceNotFoundException;
import com.tracetest.ai.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing user authentication, public registration (ROLE_USER only),
 * explicit environment-controlled account bootstrapping for Admin and Author,
 * and administrator user management.
 */
@Service
@Transactional
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${tracetest.bootstrap.admin.email:}")
    private String adminEmail;

    @Value("${tracetest.bootstrap.admin.password:}")
    private String adminPassword;

    @Value("${tracetest.bootstrap.admin.name:System Administrator}")
    private String adminName;

    @Value("${tracetest.bootstrap.author.email:}")
    private String authorEmail;

    @Value("${tracetest.bootstrap.author.password:}")
    private String authorPassword;

    @Value("${tracetest.bootstrap.author.name:Project Author}")
    private String authorName;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Public user registration.
     * Security Rule: Public registration is STRICTLY locked to ROLE_USER.
     */
    public UserResponseDto registerUser(RegisterRequestDto requestDto) {
        String cleanEmail = requestDto.getEmail().toLowerCase().trim();

        if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new IllegalArgumentException("An account with this email address already exists.");
        }

        User user = new User();
        user.setEmail(cleanEmail);
        user.setFullName(requestDto.getFullName().trim());
        user.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        // Security guarantee: Public registration ALWAYS assigns ROLE_USER
        user.setRole(Role.ROLE_USER);
        user.setEnabled(true);

        User saved = userRepository.save(user);
        log.info("Registered new public user account with ID {} and ROLE_USER", saved.getId());
        return UserResponseDto.fromEntity(saved);
    }

    /**
     * Bootstraps Administrator and Author accounts ONLY when explicitly configured via
     * environment variables/properties and ONLY when no account with that role exists yet.
     * Never hardcodes passwords, never creates default demo users, and never resets existing passwords.
     */
    public void bootstrapAccounts() {
        bootstrapPrivilegedAccount(adminEmail, adminPassword, adminName, Role.ROLE_ADMIN, "Administrator");
        bootstrapPrivilegedAccount(authorEmail, authorPassword, authorName, Role.ROLE_AUTHOR, "Author");
    }

    private void bootstrapPrivilegedAccount(String email, String rawPassword, String fullName, Role role, String label) {
        if (userRepository.countByRole(role) > 0) {
            log.debug("{} account already exists in database. Skipping bootstrap.", label);
            return;
        }

        if (email == null || email.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            log.info("{} bootstrap skipped: explicit environment credentials not provided.", label);
            return;
        }

        String normalizedEmail = email.toLowerCase().trim();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            log.warn("Cannot bootstrap {} account: email '{}' already exists with a different role.", label, normalizedEmail);
            return;
        }

        String resolvedName = (fullName != null && !fullName.trim().isEmpty()) ? fullName.trim() : label;
        User account = new User(
                normalizedEmail,
                passwordEncoder.encode(rawPassword),
                resolvedName,
                role
        );
        userRepository.save(account);
        log.info("Bootstrapped initial {} account for '{}' with role {}", label, normalizedEmail, role);
    }

    /**
     * Get all users for Admin management console.
     */
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(UserResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Toggle enabled status of a user. Admin accounts cannot be disabled.
     */
    public UserResponseDto toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (user.getRole() == Role.ROLE_ADMIN) {
            throw new IllegalArgumentException("Administrator accounts cannot be disabled.");
        }

        user.setEnabled(!user.isEnabled());
        User updated = userRepository.save(user);
        log.info("Toggled user status for ID {}: enabled={}", userId, updated.isEnabled());
        return UserResponseDto.fromEntity(updated);
    }
}
