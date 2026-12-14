package com.tracetest.ai.service;

import com.tracetest.ai.dto.TestCaseRequestDto;
import com.tracetest.ai.dto.TestCaseResponseDto;
import com.tracetest.ai.entity.TestCase;
import com.tracetest.ai.entity.TestStatus;
import com.tracetest.ai.exception.ResourceNotFoundException;
import com.tracetest.ai.repository.TestCaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class handling business logic and transactions for TestCases.
 */
@Service
@Transactional
public class TestCaseService {

    private static final Logger log = LoggerFactory.getLogger(TestCaseService.class);

    private final TestCaseRepository testCaseRepository;

    public TestCaseService(TestCaseRepository testCaseRepository) {
        this.testCaseRepository = testCaseRepository;
    }

    /**
     * Retrieve all test cases, with optional filtering by status and module name.
     */
    @Transactional(readOnly = true)
    public List<TestCaseResponseDto> getAllTestCases(TestStatus status, String moduleName) {
        log.debug("Fetching test cases with status={} and moduleName={}", status, moduleName);

        List<TestCase> testCases;
        if (status != null && moduleName != null && !moduleName.trim().isEmpty()) {
            testCases = testCaseRepository.findByStatusAndModuleNameIgnoreCaseOrderByCreatedAtDesc(status, moduleName.trim());
        } else if (status != null) {
            testCases = testCaseRepository.findByStatusOrderByCreatedAtDesc(status);
        } else if (moduleName != null && !moduleName.trim().isEmpty()) {
            testCases = testCaseRepository.findByModuleNameIgnoreCaseOrderByCreatedAtDesc(moduleName.trim());
        } else {
            testCases = testCaseRepository.findAllByOrderByCreatedAtDesc();
        }

        return testCases.stream()
                .map(TestCaseResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Retrieve a specific test case by its ID.
     */
    @Transactional(readOnly = true)
    public TestCaseResponseDto getTestCaseById(Long id) {
        log.debug("Fetching test case by ID: {}", id);
        TestCase testCase = findEntityById(id);
        return TestCaseResponseDto.fromEntity(testCase);
    }

    /**
     * Create and persist a new test case.
     */
    public TestCaseResponseDto createTestCase(TestCaseRequestDto requestDto) {
        log.info("Creating new test case with title: '{}'", requestDto.getTitle());

        TestCase testCase = new TestCase();
        testCase.setTitle(requestDto.getTitle().trim());
        testCase.setDescription(requestDto.getDescription());
        testCase.setModuleName(requestDto.getModuleName().trim());
        testCase.setTestType(requestDto.getTestType());
        testCase.setPriority(requestDto.getPriority());
        testCase.setStatus(requestDto.getStatus() != null ? requestDto.getStatus() : TestStatus.PENDING);
        testCase.setTestSteps(requestDto.getTestSteps());
        testCase.setExpectedResult(requestDto.getExpectedResult());
        testCase.setActualResult(requestDto.getActualResult());

        TestCase saved = testCaseRepository.save(testCase);
        log.info("Test case created successfully with ID: {}", saved.getId());
        return TestCaseResponseDto.fromEntity(saved);
    }

    /**
     * Update an existing test case.
     */
    public TestCaseResponseDto updateTestCase(Long id, TestCaseRequestDto requestDto) {
        log.info("Updating test case ID: {}", id);
        TestCase testCase = findEntityById(id);

        testCase.setTitle(requestDto.getTitle().trim());
        testCase.setDescription(requestDto.getDescription());
        testCase.setModuleName(requestDto.getModuleName().trim());
        testCase.setTestType(requestDto.getTestType());
        testCase.setPriority(requestDto.getPriority());
        if (requestDto.getStatus() != null) {
            testCase.setStatus(requestDto.getStatus());
        }
        testCase.setTestSteps(requestDto.getTestSteps());
        testCase.setExpectedResult(requestDto.getExpectedResult());
        testCase.setActualResult(requestDto.getActualResult());

        TestCase updated = testCaseRepository.save(testCase);
        log.info("Test case ID: {} updated successfully", updated.getId());
        return TestCaseResponseDto.fromEntity(updated);
    }

    /**
     * Delete a test case by ID.
     */
    public void deleteTestCase(Long id) {
        log.info("Deleting test case ID: {}", id);
        TestCase testCase = findEntityById(id);
        testCaseRepository.delete(testCase);
        log.info("Test case ID: {} deleted successfully", id);
    }

    /**
     * Retrieve all distinct module names present in the system.
     */
    @Transactional(readOnly = true)
    public List<String> getAllModules() {
        return testCaseRepository.findDistinctModuleNames();
    }

    /**
     * Internal helper to find an entity or throw a standard ResourceNotFoundException.
     */
    public TestCase findEntityById(Long id) {
        return testCaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TestCase", id));
    }
}
