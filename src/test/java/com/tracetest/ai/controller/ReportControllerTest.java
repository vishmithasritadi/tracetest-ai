package com.tracetest.ai.controller;

import com.tracetest.ai.config.*;
import com.tracetest.ai.dto.DashboardStatsDto;
import com.tracetest.ai.dto.ReportSummaryDto;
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

@WebMvcTest(ReportController.class)
@Import({
    GlobalExceptionHandler.class,
    SecurityConfig.class,
    RoleBasedAuthenticationSuccessHandler.class,
    CustomAuthenticationFailureHandler.class,
    CustomAccessDeniedHandler.class,
    CustomAuthenticationEntryPoint.class
})
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @DisplayName("GET /api/reports/summary without auth should return 401 Unauthorized")
    void shouldReturn401WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/reports/summary"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/reports/summary should return 200 and report payload when authenticated")
    void shouldReturnReportSummary() throws Exception {
        ReportSummaryDto report = new ReportSummaryDto();
        report.setExecutiveSummary("All systems operational.");
        DashboardStatsDto stats = new DashboardStatsDto();
        stats.setTotalTestCases(5);
        report.setMetrics(stats);

        when(dashboardService.getReportSummary()).thenReturn(report);

        mockMvc.perform(get("/api/reports/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.executiveSummary").value("All systems operational."))
                .andExpect(jsonPath("$.metrics.totalTestCases").value(5));
    }
}
