package com.tracetest.ai.controller;

import com.tracetest.ai.dto.BugRequestDto;
import com.tracetest.ai.dto.BugResponseDto;
import com.tracetest.ai.entity.BugSeverity;
import com.tracetest.ai.entity.BugStatus;
import com.tracetest.ai.service.BugService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for defect / bug lifecycle management.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class BugController {

    private final BugService bugService;

    public BugController(BugService bugService) {
        this.bugService = bugService;
    }

    /**
     * GET /api/bugs
     * List all bugs, optionally filtered by status and/or severity.
     * Response: 200 OK
     */
    @GetMapping("/bugs")
    public ResponseEntity<List<BugResponseDto>> getAllBugs(
            @RequestParam(required = false) BugStatus status,
            @RequestParam(required = false) BugSeverity severity) {
        return ResponseEntity.ok(bugService.getAllBugs(status, severity));
    }

    /**
     * GET /api/bugs/{id}
     * Retrieve a specific bug ticket.
     * Response: 200 OK
     */
    @GetMapping("/bugs/{id}")
    public ResponseEntity<BugResponseDto> getBugById(@PathVariable Long id) {
        return ResponseEntity.ok(bugService.getBugById(id));
    }

    /**
     * POST /api/bugs
     * Report a new bug.
     * Response: 201 Created
     */
    @PostMapping("/bugs")
    public ResponseEntity<BugResponseDto> createBug(@Valid @RequestBody BugRequestDto requestDto) {
        BugResponseDto created = bugService.createBug(requestDto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * PUT /api/bugs/{id}
     * Update an existing bug (e.g., status transition from OPEN to RESOLVED).
     * Response: 200 OK
     */
    @PutMapping("/bugs/{id}")
    public ResponseEntity<BugResponseDto> updateBug(
            @PathVariable Long id,
            @Valid @RequestBody BugRequestDto requestDto) {
        return ResponseEntity.ok(bugService.updateBug(id, requestDto));
    }

    /**
     * DELETE /api/bugs/{id}
     * Remove a bug ticket.
     * Response: 204 No Content
     */
    @DeleteMapping("/bugs/{id}")
    public ResponseEntity<Void> deleteBug(@PathVariable Long id) {
        bugService.deleteBug(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/test-cases/{id}/bugs
     * Get all bugs linked to a specific test case.
     * Response: 200 OK
     */
    @GetMapping("/test-cases/{id}/bugs")
    public ResponseEntity<List<BugResponseDto>> getBugsByTestCase(@PathVariable Long id) {
        return ResponseEntity.ok(bugService.getBugsByTestCase(id));
    }
}
