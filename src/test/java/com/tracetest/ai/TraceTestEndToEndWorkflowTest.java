package com.tracetest.ai;

import com.tracetest.ai.dto.*;
import com.tracetest.ai.entity.*;
import com.tracetest.ai.service.BugService;
import com.tracetest.ai.service.DashboardService;
import com.tracetest.ai.service.TestCaseService;
import com.tracetest.ai.service.TestExecutionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end integration test verifying the entire QA testing lifecycle:
 * 1. Create a TestCase (PENDING)
 * 2. Execute and FAIL test -> TestCase transitions to FAILED
 * 3. Log a linked Bug ticket (OPEN)
 * 4. Resolve Bug ticket -> transitions to RESOLVED with resolvedAt timestamp
 * 5. Re-run test with PASSED execution -> TestCase transitions to PASSED
 * 6. Verify Dashboard metrics and pass rate calculation
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TraceTestEndToEndWorkflowTest {

    @Autowired
    private TestCaseService testCaseService;

    @Autowired
    private TestExecutionService executionService;

    @Autowired
    private BugService bugService;

    @Autowired
    private DashboardService dashboardService;

    @Test
    @DisplayName("Complete QA Lifecycle: Create -> Fail -> Log Bug -> Resolve Bug -> Pass -> Dashboard Metrics")
    void testCompleteQualityAssuranceLifecycle() {
        // Step 1: Create a new test case
        TestCaseRequestDto newTc = new TestCaseRequestDto(
                "Verify Multi-Factor Authentication OTP Verification",
                "Ensure valid 6-digit OTP code successfully validates MFA step",
                "Security",
                TestType.INTEGRATION,
                TestPriority.CRITICAL,
                "1. Generate OTP for user\n2. POST /api/mfa/verify with OTP\n3. Assert HTTP 200",
                "HTTP 200 OK with session authenticated flag"
        );
        TestCaseResponseDto createdTc = testCaseService.createTestCase(newTc);

        assertThat(createdTc.getId()).isNotNull();
        assertThat(createdTc.getStatus()).isEqualTo(TestStatus.PENDING);

        // Step 2: First test execution FAILS due to bug
        ExecutionRequestDto failedRun = new ExecutionRequestDto(
                "Automation Runner",
                ExecutionStatus.FAILED,
                "OTP verification failed: Server returned HTTP 500 RedisConnectionException",
                "HTTP 500 Internal Server Error"
        );
        TestExecutionResponseDto exec1 = executionService.recordExecution(createdTc.getId(), failedRun);

        assertThat(exec1.getExecutionStatus()).isEqualTo(ExecutionStatus.FAILED);

        // Verify test case status is updated to FAILED
        TestCaseResponseDto failedTc = testCaseService.getTestCaseById(createdTc.getId());
        assertThat(failedTc.getStatus()).isEqualTo(TestStatus.FAILED);
        assertThat(failedTc.getActualResult()).contains("HTTP 500");

        // Step 3: Log a bug linked to this failed test case
        BugRequestDto bugDto = new BugRequestDto(
                createdTc.getId(),
                "Redis connection timeout during MFA OTP validation",
                "Redis session store pool exhausted when handling concurrent OTP requests",
                BugSeverity.CRITICAL,
                "Automation Runner"
        );
        BugResponseDto bug = bugService.createBug(bugDto);

        assertThat(bug.getId()).isNotNull();
        assertThat(bug.getStatus()).isEqualTo(BugStatus.OPEN);
        assertThat(bug.getTestCaseId()).isEqualTo(createdTc.getId());

        // Step 4: Developer fixes Redis connection pool, bug is RESOLVED
        BugRequestDto bugUpdateDto = new BugRequestDto(
                createdTc.getId(),
                bug.getTitle(),
                bug.getDescription(),
                bug.getSeverity(),
                bug.getReportedBy()
        );
        bugUpdateDto.setStatus(BugStatus.RESOLVED);
        BugResponseDto resolvedBug = bugService.updateBug(bug.getId(), bugUpdateDto);

        assertThat(resolvedBug.getStatus()).isEqualTo(BugStatus.RESOLVED);
        assertThat(resolvedBug.getResolvedAt()).isNotNull();

        // Step 5: QA re-executes the test case -> PASSED!
        ExecutionRequestDto passedRun = new ExecutionRequestDto(
                "Senior QA Engineer",
                ExecutionStatus.PASSED,
                "Re-tested after Redis pool configuration patch. OTP verified within 12ms.",
                "HTTP 200 OK with authenticated session"
        );
        TestExecutionResponseDto exec2 = executionService.recordExecution(createdTc.getId(), passedRun);

        assertThat(exec2.getExecutionStatus()).isEqualTo(ExecutionStatus.PASSED);

        // Verify test case status is now PASSED
        TestCaseResponseDto passedTc = testCaseService.getTestCaseById(createdTc.getId());
        assertThat(passedTc.getStatus()).isEqualTo(TestStatus.PASSED);

        // Verify execution history contains both runs (most recent first)
        List<TestExecutionResponseDto> history = executionService.getExecutionsByTestCase(createdTc.getId());
        assertThat(history).hasSize(2);
        assertThat(history.get(0).getExecutionStatus()).isEqualTo(ExecutionStatus.PASSED);
        assertThat(history.get(1).getExecutionStatus()).isEqualTo(ExecutionStatus.FAILED);

        // Step 6: Verify Dashboard calculations accurately reflect the passed test
        DashboardStatsDto stats = dashboardService.getDashboardStats();
        assertThat(stats.getTotalTestCases()).isGreaterThanOrEqualTo(1);
        assertThat(stats.getPassedTestCases()).isGreaterThanOrEqualTo(1);
        assertThat(stats.getPassRatePercentage()).isGreaterThan(0.0);
    }
}
