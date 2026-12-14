package com.tracetest.ai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tracetest.ai.config.*;
import com.tracetest.ai.dto.TestCaseRequestDto;
import com.tracetest.ai.dto.TestCaseResponseDto;
import com.tracetest.ai.entity.TestPriority;
import com.tracetest.ai.entity.TestStatus;
import com.tracetest.ai.entity.TestType;
import com.tracetest.ai.exception.GlobalExceptionHandler;
import com.tracetest.ai.exception.ResourceNotFoundException;
import com.tracetest.ai.service.CustomUserDetailsService;
import com.tracetest.ai.service.TestCaseService;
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

@WebMvcTest(TestCaseController.class)
@Import({
    GlobalExceptionHandler.class,
    SecurityConfig.class,
    RoleBasedAuthenticationSuccessHandler.class,
    CustomAuthenticationFailureHandler.class,
    CustomAccessDeniedHandler.class,
    CustomAuthenticationEntryPoint.class
})
class TestCaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TestCaseService testCaseService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @DisplayName("GET /api/test-cases without auth should return 401 Unauthorized")
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/test-cases"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/test-cases should return 200 and list when authenticated")
    void shouldReturnAllTestCases() throws Exception {
        TestCaseResponseDto dto = new TestCaseResponseDto();
        dto.setId(1L);
        dto.setTitle("Login Test");
        dto.setModuleName("Auth");
        dto.setStatus(TestStatus.PASSED);

        when(testCaseService.getAllTestCases(null, null)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/test-cases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].title").value("Login Test"))
                .andExpect(jsonPath("$[0].status").value("PASSED"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/test-cases/{id} should return 200 when found")
    void shouldReturnTestCaseById() throws Exception {
        TestCaseResponseDto dto = new TestCaseResponseDto();
        dto.setId(1L);
        dto.setTitle("Payment Test");
        dto.setModuleName("Payment");
        dto.setStatus(TestStatus.PENDING);

        when(testCaseService.getTestCaseById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/test-cases/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Payment Test"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/test-cases/{id} should return 404 when not found")
    void shouldReturn404WhenNotFound() throws Exception {
        when(testCaseService.getTestCaseById(999L))
                .thenThrow(new ResourceNotFoundException("TestCase", 999L));

        mockMvc.perform(get("/api/test-cases/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("TestCase not found with ID: 999"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("POST /api/test-cases should return 201 Created on valid input")
    void shouldCreateTestCaseWhenValid() throws Exception {
        TestCaseRequestDto request = new TestCaseRequestDto();
        request.setTitle("Search Test");
        request.setDescription("Search items by keyword");
        request.setModuleName("Search");
        request.setTestType(TestType.UI);
        request.setPriority(TestPriority.MEDIUM);

        TestCaseResponseDto response = new TestCaseResponseDto();
        response.setId(10L);
        response.setTitle("Search Test");
        response.setModuleName("Search");
        response.setStatus(TestStatus.PENDING);

        when(testCaseService.createTestCase(any(TestCaseRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/test-cases")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Search Test"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("POST /api/test-cases should return 400 Bad Request on invalid input")
    void shouldReturn400WhenValidationFails() throws Exception {
        TestCaseRequestDto invalidRequest = new TestCaseRequestDto();

        mockMvc.perform(post("/api/test-cases")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.moduleName").exists());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("DELETE /api/test-cases/{id} should return 204 No Content")
    void shouldDeleteTestCase() throws Exception {
        doNothing().when(testCaseService).deleteTestCase(1L);

        mockMvc.perform(delete("/api/test-cases/1").with(csrf()))
                .andExpect(status().isNoContent());
    }
}
