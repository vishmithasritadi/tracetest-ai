package com.tracetest.ai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tracetest.ai.config.*;
import com.tracetest.ai.dto.BugRequestDto;
import com.tracetest.ai.dto.BugResponseDto;
import com.tracetest.ai.entity.BugSeverity;
import com.tracetest.ai.entity.BugStatus;
import com.tracetest.ai.exception.GlobalExceptionHandler;
import com.tracetest.ai.exception.ResourceNotFoundException;
import com.tracetest.ai.service.BugService;
import com.tracetest.ai.service.CustomUserDetailsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BugController.class)
@Import({
    GlobalExceptionHandler.class,
    SecurityConfig.class,
    RoleBasedAuthenticationSuccessHandler.class,
    CustomAuthenticationFailureHandler.class,
    CustomAccessDeniedHandler.class,
    CustomAuthenticationEntryPoint.class
})
class BugControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BugService bugService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @DisplayName("GET /api/bugs without authentication should return 401 Unauthorized")
    void shouldReturn401WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/bugs"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/bugs should return 200 and bug list when authenticated")
    void shouldReturnAllBugs() throws Exception {
        BugResponseDto bug = new BugResponseDto();
        bug.setId(1L);
        bug.setTitle("Memory leak defect");
        bug.setSeverity(BugSeverity.CRITICAL);
        bug.setStatus(BugStatus.OPEN);

        when(bugService.getAllBugs(null, null)).thenReturn(List.of(bug));

        mockMvc.perform(get("/api/bugs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].title").value("Memory leak defect"))
                .andExpect(jsonPath("$[0].severity").value("CRITICAL"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/bugs/{id} should return 200 when found")
    void shouldReturnBugById() throws Exception {
        BugResponseDto bug = new BugResponseDto();
        bug.setId(2L);
        bug.setTitle("NPE on checkout");
        bug.setSeverity(BugSeverity.HIGH);

        when(bugService.getBugById(2L)).thenReturn(bug);

        mockMvc.perform(get("/api/bugs/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.title").value("NPE on checkout"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/bugs/{id} should return 404 when bug does not exist")
    void shouldReturn404WhenBugNotFound() throws Exception {
        when(bugService.getBugById(999L))
                .thenThrow(new ResourceNotFoundException("Bug", 999L));

        mockMvc.perform(get("/api/bugs/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("POST /api/bugs should create bug with 201 Created on valid input")
    void shouldCreateBugWhenValid() throws Exception {
        BugRequestDto request = new BugRequestDto(
                1L,
                "Button click unresponsive",
                "Submit button does not trigger onClick handler",
                BugSeverity.MEDIUM,
                "Tester"
        );

        BugResponseDto response = new BugResponseDto();
        response.setId(5L);
        response.setTitle("Button click unresponsive");
        response.setStatus(BugStatus.OPEN);

        when(bugService.createBug(any(BugRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/bugs")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("Button click unresponsive"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("POST /api/bugs should return 400 Bad Request on invalid input")
    void shouldReturn400WhenValidationFails() throws Exception {
        BugRequestDto invalidRequest = new BugRequestDto();

        mockMvc.perform(post("/api/bugs")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("POST /api/bugs without CSRF token should return 403 Forbidden")
    void shouldReturn403WhenCsrfMissing() throws Exception {
        BugRequestDto request = new BugRequestDto(
                1L,
                "Missing CSRF test",
                "Description",
                BugSeverity.LOW,
                "Tester"
        );

        mockMvc.perform(post("/api/bugs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("DELETE /api/bugs/{id} should return 204 No Content")
    void shouldDeleteBug() throws Exception {
        doNothing().when(bugService).deleteBug(1L);

        mockMvc.perform(delete("/api/bugs/1").with(csrf()))
                .andExpect(status().isNoContent());
    }
}
