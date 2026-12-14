package com.tracetest.ai.service;

import com.tracetest.ai.dto.ExecutionRequestDto;
import com.tracetest.ai.dto.TestExecutionResponseDto;
import com.tracetest.ai.entity.ExecutionStatus;
import com.tracetest.ai.entity.TestCase;
import com.tracetest.ai.entity.TestExecution;
import com.tracetest.ai.entity.TestStatus;
import com.tracetest.ai.exception.ResourceNotFoundException;
import com.tracetest.ai.repository.TestCaseRepository;
import com.tracetest.ai.repository.TestExecutionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing test execution history and status transitions.
 */
@Service
@Transactional
public class TestExecutionService {

    private static final Logger log = LoggerFactory.getLogger(TestExecutionService.class);

    private final TestCaseRepository testCaseRepository;
    private final TestExecutionRepository executionRepository;

    public TestExecutionService(TestCaseRepository testCaseRepository, TestExecutionRepository executionRepository) {
        this.testCaseRepository = testCaseRepository;
        this.executionRepository = executionRepository;
    }

    /**
     * Record a new execution run for a test case.
     * Automatically syncs the TestCase status and actual result based on execution outcome.
     */
    public TestExecutionResponseDto recordExecution(Long testCaseId, ExecutionRequestDto requestDto) {
        log.info("Recording test execution for TestCase ID: {}, status: {}", testCaseId, requestDto.getStatus());

        TestCase testCase = testCaseRepository.findById(testCaseId)
                .orElseThrow(() -> new ResourceNotFoundException("TestCase", testCaseId));

        // 1. Sync the test case's status based on execution result
        if (requestDto.getStatus() == ExecutionStatus.PASSED) {
            testCase.setStatus(TestStatus.PASSED);
        } else if (requestDto.getStatus() == ExecutionStatus.FAILED) {
            testCase.setStatus(TestStatus.FAILED);
        } else if (requestDto.getStatus() == ExecutionStatus.BLOCKED) {
            testCase.setStatus(TestStatus.PENDING);
        }

        // 2. Update actual result if provided in the run
        if (requestDto.getActualResult() != null && !requestDto.getActualResult().trim().isEmpty()) {
            testCase.setActualResult(requestDto.getActualResult().trim());
        }

        // 3. Create and save the audit record
        TestExecution execution = new TestExecution(
                testCase,
                requestDto.getExecutedBy().trim(),
                requestDto.getStatus(),
                requestDto.getExecutionNotes()
        );

        TestExecution savedExecution = executionRepository.save(execution);
        testCaseRepository.save(testCase);

        log.info("Execution recorded successfully with ID: {} for TestCase ID: {}", savedExecution.getId(), testCaseId);
        return TestExecutionResponseDto.fromEntity(savedExecution);
    }

    /**
     * Retrieve complete execution history for a specific test case.
     */
    @Transactional(readOnly = true)
    public List<TestExecutionResponseDto> getExecutionsByTestCase(Long testCaseId) {
        if (!testCaseRepository.existsById(testCaseId)) {
            throw new ResourceNotFoundException("TestCase", testCaseId);
        }

        return executionRepository.findByTestCaseIdOrderByExecutedAtDesc(testCaseId)
                .stream()
                .map(TestExecutionResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Retrieve the most recent test executions across all test cases.
     */
    @Transactional(readOnly = true)
    public List<TestExecutionResponseDto> getRecentExecutions() {
        return executionRepository.findTop10ByOrderByExecutedAtDesc()
                .stream()
                .map(TestExecutionResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
}
