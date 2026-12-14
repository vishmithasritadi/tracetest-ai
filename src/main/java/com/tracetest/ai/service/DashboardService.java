package com.tracetest.ai.service;

import com.tracetest.ai.dto.BugResponseDto;
import com.tracetest.ai.dto.DashboardStatsDto;
import com.tracetest.ai.dto.ReportSummaryDto;
import com.tracetest.ai.dto.TestCaseResponseDto;
import com.tracetest.ai.entity.*;
import com.tracetest.ai.repository.BugRepository;
import com.tracetest.ai.repository.TestCaseRepository;
import com.tracetest.ai.repository.TestExecutionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service calculating aggregate quality analytics and reporting metrics.
 */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final TestCaseRepository testCaseRepository;
    private final TestExecutionRepository executionRepository;
    private final BugRepository bugRepository;

    public DashboardService(TestCaseRepository testCaseRepository,
                            TestExecutionRepository executionRepository,
                            BugRepository bugRepository) {
        this.testCaseRepository = testCaseRepository;
        this.executionRepository = executionRepository;
        this.bugRepository = bugRepository;
    }

    /**
     * Compute platform-wide test metrics, pass rates, bug breakdowns, and module coverage.
     */
    public DashboardStatsDto getDashboardStats() {
        DashboardStatsDto stats = new DashboardStatsDto();

        long total = testCaseRepository.count();
        long passed = testCaseRepository.countByStatus(TestStatus.PASSED);
        long failed = testCaseRepository.countByStatus(TestStatus.FAILED);
        long pending = testCaseRepository.countByStatus(TestStatus.PENDING);

        double passRate = (total == 0) ? 0.0 : Math.round(((double) passed / total * 100.0) * 10.0) / 10.0;

        stats.setTotalTestCases(total);
        stats.setPassedTestCases(passed);
        stats.setFailedTestCases(failed);
        stats.setPendingTestCases(pending);
        stats.setPassRatePercentage(passRate);

        stats.setTotalBugs(bugRepository.count());
        stats.setOpenBugs(bugRepository.countByStatus(BugStatus.OPEN));
        stats.setInProgressBugs(bugRepository.countByStatus(BugStatus.IN_PROGRESS));
        stats.setResolvedBugs(bugRepository.countByStatus(BugStatus.RESOLVED) + bugRepository.countByStatus(BugStatus.CLOSED));
        stats.setCriticalBugs(bugRepository.countBySeverity(BugSeverity.CRITICAL));

        stats.setTotalExecutions(executionRepository.count());

        // Compute module breakdown
        List<TestCase> allTests = testCaseRepository.findAll();
        Map<String, Long> moduleStats = allTests.stream()
                .filter(t -> t.getModuleName() != null)
                .collect(Collectors.groupingBy(TestCase::getModuleName, LinkedHashMap::new, Collectors.counting()));
        stats.setModuleStats(moduleStats);

        // Compute priority breakdown
        Map<String, Long> priorityStats = allTests.stream()
                .filter(t -> t.getPriority() != null)
                .collect(Collectors.groupingBy(t -> t.getPriority().name(), LinkedHashMap::new, Collectors.counting()));
        stats.setPriorityStats(priorityStats);

        return stats;
    }

    /**
     * Generate an executive test summary report.
     */
    public ReportSummaryDto getReportSummary() {
        DashboardStatsDto metrics = getDashboardStats();

        ReportSummaryDto report = new ReportSummaryDto();
        report.setGeneratedAt(LocalDateTime.now());
        report.setMetrics(metrics);

        // Failed test cases needing attention
        List<TestCaseResponseDto> failedTests = testCaseRepository.findByStatusOrderByCreatedAtDesc(TestStatus.FAILED)
                .stream()
                .map(TestCaseResponseDto::fromEntity)
                .collect(Collectors.toList());
        report.setCriticalOrFailedTests(failedTests);

        // Active bugs (OPEN and IN_PROGRESS)
        List<BugResponseDto> activeBugs = bugRepository.findAllByOrderByReportedAtDesc().stream()
                .filter(b -> b.getStatus() == BugStatus.OPEN || b.getStatus() == BugStatus.IN_PROGRESS)
                .map(BugResponseDto::fromEntity)
                .collect(Collectors.toList());
        report.setActiveBugs(activeBugs);

        // Formulate readable executive summary
        String summary = String.format(
                "TraceTest AI Quality Assurance Report: %d total test cases registered. Currently, %d passed (%.1f%% pass rate), " +
                "%d failed, and %d pending execution. %d active defects require engineer triage (%d Critical, %d In-Progress).",
                metrics.getTotalTestCases(),
                metrics.getPassedTestCases(),
                metrics.getPassRatePercentage(),
                metrics.getFailedTestCases(),
                metrics.getPendingTestCases(),
                activeBugs.size(),
                metrics.getCriticalBugs(),
                metrics.getInProgressBugs()
        );
        report.setExecutiveSummary(summary);

        return report;
    }
}
