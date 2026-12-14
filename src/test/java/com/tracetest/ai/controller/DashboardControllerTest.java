package com.tracetest.ai.controller;

import com.tracetest.ai.config.*;
import com.tracetest.ai.dto.DashboardStatsDto;
import com.tracetest.ai.exception.GlobalExceptionHandler;
import com.tracetest.ai.service.CustomUserDetailsService;
import com.tracetest.ai.service.DashboardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
@Import({
    GlobalExceptionHandler.class,
    SecurityConfig.class,
    RoleBasedAuthenticationSuccessHandler.class,
    CustomAuthenticationFailureHandler.class,
    CustomAccessDeniedHandler.class,
    CustomAuthenticationEntryPoint.class
})
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @DisplayName("GET /api/dashboard/stats without auth should return 401 Unauthorized")
    void shouldReturn401WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/dashboard/stats"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/dashboard/stats should return 200 and stats payload when authenticated")
    void shouldReturnDashboardStats() throws Exception {
        DashboardStatsDto stats = new DashboardStatsDto();
        stats.setTotalTestCases(10);
        stats.setPassedTestCases(8);
        stats.setFailedTestCases(1);
        stats.setPendingTestCases(1);
        stats.setPassRatePercentage(80.0);
        stats.setTotalBugs(2);

        when(dashboardService.getDashboardStats()).thenReturn(stats);

        mockMvc.perform(get("/api/dashboard/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTestCases").value(10))
                .andExpect(jsonPath("$.passedTestCases").value(8))
                .andExpect(jsonPath("$.passRatePercentage").value(80.0));
    }
}
