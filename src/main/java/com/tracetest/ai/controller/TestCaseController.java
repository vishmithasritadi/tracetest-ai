package com.tracetest.ai.controller;

import com.tracetest.ai.dto.TestCaseRequestDto;
import com.tracetest.ai.dto.TestCaseResponseDto;
import com.tracetest.ai.entity.TestStatus;
import com.tracetest.ai.service.TestCaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller exposing CRUD endpoints for TestCase management.
 */
@RestController
@RequestMapping("/api/test-cases")
@CrossOrigin(origins = "*")
public class TestCaseController {

    private final TestCaseService testCaseService;

    public TestCaseController(TestCaseService testCaseService) {
        this.testCaseService = testCaseService;
    }

    /**
     * GET /api/test-cases
     * List all test cases with optional status and module filters.
     * Response: 200 OK
     */
    @GetMapping
    public ResponseEntity<List<TestCaseResponseDto>> getAllTestCases(
            @RequestParam(required = false) TestStatus status,
            @RequestParam(required = false) String module) {
        List<TestCaseResponseDto> testCases = testCaseService.getAllTestCases(status, module);
        return ResponseEntity.ok(testCases);
    }

    /**
     * GET /api/test-cases/{id}
     * Retrieve a specific test case by ID.
     * Response: 200 OK (or 404 if not found)
     */
    @GetMapping("/{id}")
    public ResponseEntity<TestCaseResponseDto> getTestCaseById(@PathVariable Long id) {
        TestCaseResponseDto testCase = testCaseService.getTestCaseById(id);
        return ResponseEntity.ok(testCase);
    }

    /**
     * POST /api/test-cases
     * Create a new test case.
     * Response: 201 Created
     */
    @PostMapping
    public ResponseEntity<TestCaseResponseDto> createTestCase(@Valid @RequestBody TestCaseRequestDto requestDto) {
        TestCaseResponseDto created = testCaseService.createTestCase(requestDto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * PUT /api/test-cases/{id}
     * Update an existing test case.
     * Response: 200 OK (or 404 if not found)
     */
    @PutMapping("/{id}")
    public ResponseEntity<TestCaseResponseDto> updateTestCase(
            @PathVariable Long id,
            @Valid @RequestBody TestCaseRequestDto requestDto) {
        TestCaseResponseDto updated = testCaseService.updateTestCase(id, requestDto);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/test-cases/{id}
     * Remove a test case.
     * Response: 204 No Content (or 404 if not found)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTestCase(@PathVariable Long id) {
        testCaseService.deleteTestCase(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/test-cases/modules
     * Retrieve list of unique modules.
     * Response: 200 OK
     */
    @GetMapping("/modules")
    public ResponseEntity<List<String>> getAllModules() {
        return ResponseEntity.ok(testCaseService.getAllModules());
    }
}
