package com.tracetest.ai.service;

import com.tracetest.ai.dto.ExecutionRequestDto;
import com.tracetest.ai.dto.TestExecutionResponseDto;
import com.tracetest.ai.entity.*;
import com.tracetest.ai.repository.TestCaseRepository;
import com.tracetest.ai.repository.TestExecutionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TestExecutionServiceTest {

    @Autowired
    private TestExecutionService executionService;

    @Autowired
    private TestCaseRepository testCaseRepository;

    @Autowired
    private TestExecutionRepository executionRepository;

    private TestCase testCase;

    @BeforeEach
    void setUp() {
        testCase = new TestCase(
                "Execution Workflow Test",
                "Testing execution recording",
                "Core",
                TestType.INTEGRATION,
                TestPriority.HIGH,
                "Step 1",
                "Expect success"
        );
        testCase.setStatus(TestStatus.PENDING);
        testCase = testCaseRepository.save(testCase);
    }

    @Test
    @DisplayName("Recording FAILED execution should update TestCase status to FAILED and save history")
    void recordFailedExecutionShouldUpdateStatus() {
        ExecutionRequestDto request = new ExecutionRequestDto(
                "Tester Alice",
                ExecutionStatus.FAILED,
                "Assertion failed at line 45",
                "Returned 500 error"
        );

        TestExecutionResponseDto response = executionService.recordExecution(testCase.getId(), request);

        assertThat(response.getId()).isNotNull();
        assertThat(response.getExecutionStatus()).isEqualTo(ExecutionStatus.FAILED);
        assertThat(response.getExecutedBy()).isEqualTo("Tester Alice");

        // Verify test case was updated in DB
        TestCase updatedTc = testCaseRepository.findById(testCase.getId()).orElseThrow();
        assertThat(updatedTc.getStatus()).isEqualTo(TestStatus.FAILED);
        assertThat(updatedTc.getActualResult()).isEqualTo("Returned 500 error");

        // Verify history list
        List<TestExecutionResponseDto> history = executionService.getExecutionsByTestCase(testCase.getId());
        assertThat(history).isNotEmpty();
        assertThat(history.get(0).getExecutionNotes()).contains("Assertion failed");
    }

    @Test
    @DisplayName("Recording PASSED execution should update TestCase status to PASSED")
    void recordPassedExecutionShouldUpdateStatus() {
        ExecutionRequestDto request = new ExecutionRequestDto(
                "Tester Bob",
                ExecutionStatus.PASSED,
                "All checks passed smoothly",
                "HTTP 200 OK"
        );

        executionService.recordExecution(testCase.getId(), request);

        TestCase updatedTc = testCaseRepository.findById(testCase.getId()).orElseThrow();
        assertThat(updatedTc.getStatus()).isEqualTo(TestStatus.PASSED);
        assertThat(updatedTc.getActualResult()).isEqualTo("HTTP 200 OK");
    }
}
