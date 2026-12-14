package com.tracetest.ai.repository;

import com.tracetest.ai.entity.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class TestCaseRepositoryTest {

    @Autowired
    private TestCaseRepository testCaseRepository;

    @Autowired
    private TestExecutionRepository executionRepository;

    @Autowired
    private BugRepository bugRepository;

    @Test
    @DisplayName("Should persist and retrieve test case by status")
    void testCreateAndFindByStatus() {
        TestCase tc = new TestCase(
                "Verify Order Placement",
                "Ensure authenticated user can place an order",
                "Order Management",
                TestType.INTEGRATION,
                TestPriority.HIGH,
                "1. Add item\n2. Place order",
                "Order created with status PENDING"
        );
        tc.setStatus(TestStatus.PASSED);
        TestCase saved = testCaseRepository.save(tc);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();

        List<TestCase> passedTests = testCaseRepository.findByStatusOrderByCreatedAtDesc(TestStatus.PASSED);
        assertThat(passedTests).isNotEmpty();
        assertThat(passedTests.stream().anyMatch(t -> t.getTitle().equals("Verify Order Placement"))).isTrue();
    }

    @Test
    @DisplayName("Should save test execution history associated with test case")
    void testExecutionHistoryAssociation() {
        TestCase tc = new TestCase(
                "Verify Payment Callback",
                "Verify callback webhook",
                "Payment",
                TestType.INTEGRATION,
                TestPriority.CRITICAL,
                "Send webhook payload",
                "Webhook processed"
        );
        TestCase savedTc = testCaseRepository.save(tc);

        TestExecution execution = new TestExecution(
                savedTc,
                "QA Lead",
                ExecutionStatus.PASSED,
                "Signature verification succeeded."
        );
        TestExecution savedExec = executionRepository.save(execution);

        assertThat(savedExec.getId()).isNotNull();
        assertThat(savedExec.getExecutedAt()).isNotNull();

        List<TestExecution> history = executionRepository.findByTestCaseIdOrderByExecutedAtDesc(savedTc.getId());
        assertThat(history).hasSize(1);
        assertThat(history.get(0).getExecutedBy()).isEqualTo("QA Lead");
    }

    @Test
    @DisplayName("Should link bug to failed test case")
    void testBugAssociationWithTestCase() {
        TestCase tc = testCaseRepository.save(new TestCase(
                "Verify PDF Export",
                "Export receipt as PDF",
                "Billing",
                TestType.UNIT,
                TestPriority.MEDIUM,
                "Click Export PDF",
                "PDF file downloaded"
        ));

        Bug bug = new Bug(
                tc,
                "PDF exporter generates 0-byte corrupt file",
                "Export stream closes prematurely on Windows",
                BugSeverity.HIGH,
                "Test Engineer"
        );
        Bug savedBug = bugRepository.save(bug);

        assertThat(savedBug.getId()).isNotNull();
        assertThat(savedBug.getStatus()).isEqualTo(BugStatus.OPEN);

        List<Bug> bugs = bugRepository.findByTestCaseIdOrderByReportedAtDesc(tc.getId());
        assertThat(bugs).hasSize(1);
        assertThat(bugs.get(0).getTitle()).contains("corrupt file");
    }
}
