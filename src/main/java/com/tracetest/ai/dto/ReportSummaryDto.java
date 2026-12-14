package com.tracetest.ai.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Report payload summarizing testing progress, pass/fail counts, and detected issues.
 */
public class ReportSummaryDto {

    private LocalDateTime generatedAt;
    private DashboardStatsDto metrics;
    private List<TestCaseResponseDto> criticalOrFailedTests;
    private List<BugResponseDto> activeBugs;
    private String executiveSummary;

    public ReportSummaryDto() {
        this.generatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public DashboardStatsDto getMetrics() {
        return metrics;
    }

    public void setMetrics(DashboardStatsDto metrics) {
        this.metrics = metrics;
    }

    public List<TestCaseResponseDto> getCriticalOrFailedTests() {
        return criticalOrFailedTests;
    }

    public void setCriticalOrFailedTests(List<TestCaseResponseDto> criticalOrFailedTests) {
        this.criticalOrFailedTests = criticalOrFailedTests;
    }

    public List<BugResponseDto> getActiveBugs() {
        return activeBugs;
    }

    public void setActiveBugs(List<BugResponseDto> activeBugs) {
        this.activeBugs = activeBugs;
    }

    public String getExecutiveSummary() {
        return executiveSummary;
    }

    public void setExecutiveSummary(String executiveSummary) {
        this.executiveSummary = executiveSummary;
    }
}
