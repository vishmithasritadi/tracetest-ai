package com.tracetest.ai.controller;

import com.tracetest.ai.dto.ReportSummaryDto;
import com.tracetest.ai.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller generating structured QA summary reports.
 */
@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final DashboardService dashboardService;

    public ReportController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * GET /api/reports/summary
     * Generate an executive QA summary report showing pass/fail counts, metrics, and detected issues.
     * Response: 200 OK
     */
    @GetMapping("/summary")
    public ResponseEntity<ReportSummaryDto> getReportSummary() {
        return ResponseEntity.ok(dashboardService.getReportSummary());
    }
}
