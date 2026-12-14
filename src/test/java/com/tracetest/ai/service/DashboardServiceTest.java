package com.tracetest.ai.service;

import com.tracetest.ai.dto.DashboardStatsDto;
import com.tracetest.ai.dto.ReportSummaryDto;
import com.tracetest.ai.entity.*;
import com.tracetest.ai.repository.BugRepository;
import com.tracetest.ai.repository.TestCaseRepository;
import com.tracetest.ai.repository.TestExecutionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DashboardServiceTest {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private TestCaseRepository testCaseRepository;

    @Autowired
    private TestExecutionRepository executionRepository;

    @Autowired
    private BugRepository bugRepository;

    @Test
    @DisplayName("Should return zero metrics when database is empty")
    void testGetDashboardStatsWhenEmpty() {
        DashboardStatsDto stats = dashboardService.getDashboardStats();

        assertThat(stats).isNotNull();
        assertThat(stats.getTotalTestCases()).isZero();
        assertThat(stats.getPassedTestCases()).isZero();
        assertThat(stats.getFailedTestCases()).isZero();
        assertThat(stats.getPendingTestCases()).isZero();
        assertThat(stats.getPassRatePercentage()).isEqualTo(0.0);
        assertThat(stats.getTotalBugs()).isZero();
    }

    @Test
    @DisplayName("Should compute accurate dashboard statistics from persisted database records")
    void testGetDashboardStats() {
        TestCase passedTc = new TestCase("Valid Login", "Desc", "Authentication", TestType.INTEGRATION, TestPriority.HIGH, "Step", "Expect");
        passedTc.setStatus(TestStatus.PASSED);
        passedTc = testCaseRepository.save(passedTc);
        executionRepository.save(new TestExecution(passedTc, "QA User", ExecutionStatus.PASSED, "OK"));

        TestCase failedTc = new TestCase("Cart Discount", "Desc", "Checkout", TestType.SYSTEM, TestPriority.MEDIUM, "Step", "Expect");
        failedTc.setStatus(TestStatus.FAILED);
        failedTc = testCaseRepository.save(failedTc);
        executionRepository.save(new TestExecution(failedTc, "QA User", ExecutionStatus.FAILED, "Mismatch"));

        TestCase pendingTc = new TestCase("Search Filter", "Desc", "Search", TestType.UI, TestPriority.LOW, "Step", "Expect");
        pendingTc.setStatus(TestStatus.PENDING);
        testCaseRepository.save(pendingTc);

        Bug criticalBug = new Bug(failedTc, "Double discount applied", "Details", BugSeverity.CRITICAL, "QA User");
        criticalBug.setStatus(BugStatus.OPEN);
        bugRepository.save(criticalBug);

        DashboardStatsDto stats = dashboardService.getDashboardStats();

        assertThat(stats).isNotNull();
        assertThat(stats.getTotalTestCases()).isEqualTo(3);
        assertThat(stats.getPassedTestCases()).isEqualTo(1);
        assertThat(stats.getFailedTestCases()).isEqualTo(1);
        assertThat(stats.getPendingTestCases()).isEqualTo(1);
        assertThat(stats.getPassRatePercentage()).isEqualTo(33.3);
        assertThat(stats.getTotalExecutions()).isEqualTo(2);
        assertThat(stats.getTotalBugs()).isEqualTo(1);
        assertThat(stats.getOpenBugs()).isEqualTo(1);
        assertThat(stats.getCriticalBugs()).isEqualTo(1);
        assertThat(stats.getModuleStats()).containsEntry("Authentication", 1L);
        assertThat(stats.getModuleStats()).containsEntry("Checkout", 1L);
        assertThat(stats.getModuleStats()).containsEntry("Search", 1L);
    }

    @Test
    @DisplayName("Should generate executive report with metrics and summary from database records")
    void testGetReportSummary() {
        TestCase failedTc = new TestCase("Payment Decline", "Desc", "Payment", TestType.INTEGRATION, TestPriority.CRITICAL, "Step", "Expect");
        failedTc.setStatus(TestStatus.FAILED);
        failedTc = testCaseRepository.save(failedTc);

        Bug openBug = new Bug(failedTc, "Unhandled NPE", "Throws NPE", BugSeverity.HIGH, "QA User");
        openBug.setStatus(BugStatus.OPEN);
        bugRepository.save(openBug);

        ReportSummaryDto report = dashboardService.getReportSummary();

        assertThat(report).isNotNull();
        assertThat(report.getMetrics().getTotalTestCases()).isEqualTo(1);
        assertThat(report.getCriticalOrFailedTests()).hasSize(1);
        assertThat(report.getActiveBugs()).hasSize(1);
        assertThat(report.getExecutiveSummary()).contains("TraceTest AI Quality Assurance Report");
    }
}
