package com.tracetest.ai.controller;

import com.tracetest.ai.dto.ExecutionRequestDto;
import com.tracetest.ai.dto.TestExecutionResponseDto;
import com.tracetest.ai.service.TestExecutionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for executing tests and viewing run history.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class TestExecutionController {

    private final TestExecutionService executionService;

    public TestExecutionController(TestExecutionService executionService) {
        this.executionService = executionService;
    }

    /**
     * POST /api/test-cases/{id}/execute
     * Record a test execution attempt and update test case status.
     * Response: 201 Created
     */
    @PostMapping("/test-cases/{id}/execute")
    public ResponseEntity<TestExecutionResponseDto> executeTestCase(
            @PathVariable Long id,
            @Valid @RequestBody ExecutionRequestDto requestDto) {
        TestExecutionResponseDto recorded = executionService.recordExecution(id, requestDto);
        return new ResponseEntity<>(recorded, HttpStatus.CREATED);
    }

    /**
     * GET /api/test-cases/{id}/executions
     * Retrieve full execution history for a specific test case.
     * Response: 200 OK
     */
    @GetMapping("/test-cases/{id}/executions")
    public ResponseEntity<List<TestExecutionResponseDto>> getTestCaseExecutions(@PathVariable Long id) {
        return ResponseEntity.ok(executionService.getExecutionsByTestCase(id));
    }

    /**
     * GET /api/executions/recent
     * Retrieve the 10 most recent executions across the entire application.
     * Response: 200 OK
     */
    @GetMapping("/executions/recent")
    public ResponseEntity<List<TestExecutionResponseDto>> getRecentExecutions() {
        return ResponseEntity.ok(executionService.getRecentExecutions());
    }
}
