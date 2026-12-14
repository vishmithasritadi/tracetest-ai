package com.tracetest.ai.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tracetest.ai.dto.RegisterRequestDto;
import com.tracetest.ai.entity.Role;
import com.tracetest.ai.entity.User;
import com.tracetest.ai.repository.UserRepository;
import com.tracetest.ai.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityAuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthService authService;

    private static final String TEST_SECRET = "TestPass#2026";

    @BeforeEach
    void setUpUsers() {
        userRepository.save(new User("admin.test@tracetest.ai", passwordEncoder.encode(TEST_SECRET), "Admin Test", Role.ROLE_ADMIN));
        userRepository.save(new User("author.test@tracetest.ai", passwordEncoder.encode(TEST_SECRET), "Author Test", Role.ROLE_AUTHOR));
        userRepository.save(new User("user.test@tracetest.ai", passwordEncoder.encode(TEST_SECRET), "Regular User", Role.ROLE_USER));
    }

    @Test
    @DisplayName("Initial entry page loads with all three login options and zero exposed passwords")
    void landingPageShouldDisplayThreeLoginTabsWithoutExposedSecrets() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));

        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("User Login")))
                .andExpect(content().string(containsString("Author Login")))
                .andExpect(content().string(containsString("Admin Login")))
                .andExpect(content().string(not(containsString("Admin@TraceTest2026"))))
                .andExpect(content().string(not(containsString("Author@TraceTest2026"))))
                .andExpect(content().string(not(containsString("User@TraceTest2026"))));
    }

    @Test
    @DisplayName("Unauthenticated requests to protected APIs return 401 and protected views redirect to login")
    void unauthenticatedRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/api/test-cases")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/bugs")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/dashboard/stats")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/reports/summary")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/author/overview")).andExpect(status().isUnauthorized());

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/?error=*"));
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/?error=*"));
        mockMvc.perform(get("/author"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/?error=*"));
    }

    @Test
    @DisplayName("Public registration assigns ROLE_USER only even if payload tries to inject ROLE_ADMIN")
    void publicRegistrationCannotAssignPrivilegedRoles() throws Exception {
        String maliciousJson = """
                {
                  "fullName": "Sneaky Tester",
                  "email": "sneaky@example.com",
                  "password": "Password123!",
                  "role": "ROLE_ADMIN"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maliciousJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("sneaky@example.com"))
                .andExpect(jsonPath("$.role").value("ROLE_USER"));

        User persisted = userRepository.findByEmailIgnoreCase("sneaky@example.com").orElseThrow();
        assertThat(persisted.getRole()).isEqualTo(Role.ROLE_USER);
        assertThat(persisted.getPassword()).isNotEqualTo("Password123!");
        assertThat(passwordEncoder.matches("Password123!", persisted.getPassword())).isTrue();
    }

    @Test
    @DisplayName("Admin logs in via Admin tab -> /admin and accesses admin, author, and dashboard APIs")
    void adminLoginAndAccessVerification() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", "admin.test@tracetest.ai")
                        .param("password", TEST_SECRET)
                        .param("loginType", "ADMIN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/api/admin/stats").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/users").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/api/author/overview").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/api/dashboard/stats").session(session)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Author logs in via Author tab -> /author and is denied /api/admin/** with 403")
    void authorLoginAndRoleBoundaries() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", "author.test@tracetest.ai")
                        .param("password", TEST_SECRET)
                        .param("loginType", "AUTHOR"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/author"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/api/author/overview").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.project.author").value("Author Test"));
        mockMvc.perform(get("/api/dashboard/stats").session(session)).andExpect(status().isOk());

        // Forbidden for Author
        mockMvc.perform(get("/api/admin/users").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/?error=*"));
    }

    @Test
    @DisplayName("Regular user logs in via User tab -> /dashboard and is denied Admin & Author workspaces")
    void regularUserLoginAndRoleBoundaries() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", "user.test@tracetest.ai")
                        .param("password", TEST_SECRET)
                        .param("loginType", "USER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/api/dashboard/stats").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/api/test-cases").session(session)).andExpect(status().isOk());

        // Forbidden for regular User
        mockMvc.perform(get("/api/admin/users").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/author/overview").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/?error=*"));
        mockMvc.perform(get("/author").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/?error=*"));
    }

    @Test
    @DisplayName("Selecting Admin or Author tab does not elevate a regular user's privileges")
    void selectingWrongLoginTabDeniesAccessAndInvalidatesSession() throws Exception {
        MvcResult adminAttempt = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", "user.test@tracetest.ai")
                        .param("password", TEST_SECRET)
                        .param("loginType", "ADMIN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/?error=*&tab=admin"))
                .andReturn();

        MockHttpSession invalidatedSession = (MockHttpSession) adminAttempt.getRequest().getSession(false);
        assertThat(invalidatedSession == null || invalidatedSession.isInvalid()).isTrue();

        MvcResult authorAttempt = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", "user.test@tracetest.ai")
                        .param("password", TEST_SECRET)
                        .param("loginType", "AUTHOR"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/?error=*&tab=author"))
                .andReturn();

        MockHttpSession invalidatedAuthorSession = (MockHttpSession) authorAttempt.getRequest().getSession(false);
        assertThat(invalidatedAuthorSession == null || invalidatedAuthorSession.isInvalid()).isTrue();
    }

    @Test
    @DisplayName("Logout invalidates session so subsequent API calls return 401")
    void logoutInvalidatesSession() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", "user.test@tracetest.ai")
                        .param("password", TEST_SECRET)
                        .param("loginType", "USER"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/api/test-cases").session(session)).andExpect(status().isOk());

        mockMvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?logout=true"));

        assertThat(session.isInvalid()).isTrue();
        mockMvc.perform(get("/api/test-cases").session(session)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Bootstrap skips when env not set and never overwrites existing admin password")
    void bootstrapIsIdempotentAndDoesNotResetPasswords() {
        User existingAdmin = userRepository.findByEmailIgnoreCase("admin.test@tracetest.ai").orElseThrow();
        String originalHash = existingAdmin.getPassword();

        ReflectionTestUtils.setField(authService, "adminEmail", "other.admin@tracetest.ai");
        ReflectionTestUtils.setField(authService, "adminPassword", "NewAttemptPass#99");
        authService.bootstrapAccounts();

        // Since a ROLE_ADMIN already exists, no second admin is bootstrapped and original hash is untouched
        assertThat(userRepository.countByRole(Role.ROLE_ADMIN)).isEqualTo(1);
        User reloadedAdmin = userRepository.findByEmailIgnoreCase("admin.test@tracetest.ai").orElseThrow();
        assertThat(reloadedAdmin.getPassword()).isEqualTo(originalHash);
    }
}
