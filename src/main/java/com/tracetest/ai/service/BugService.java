package com.tracetest.ai.service;

import com.tracetest.ai.dto.BugRequestDto;
import com.tracetest.ai.dto.BugResponseDto;
import com.tracetest.ai.entity.Bug;
import com.tracetest.ai.entity.BugSeverity;
import com.tracetest.ai.entity.BugStatus;
import com.tracetest.ai.entity.TestCase;
import com.tracetest.ai.exception.ResourceNotFoundException;
import com.tracetest.ai.repository.BugRepository;
import com.tracetest.ai.repository.TestCaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing Bug defect lifecycle, filtering, and associations.
 */
@Service
@Transactional
public class BugService {

    private static final Logger log = LoggerFactory.getLogger(BugService.class);

    private final BugRepository bugRepository;
    private final TestCaseRepository testCaseRepository;

    public BugService(BugRepository bugRepository, TestCaseRepository testCaseRepository) {
        this.bugRepository = bugRepository;
        this.testCaseRepository = testCaseRepository;
    }

    /**
     * Retrieve all bugs with optional filtering by status and severity.
     */
    @Transactional(readOnly = true)
    public List<BugResponseDto> getAllBugs(BugStatus status, BugSeverity severity) {
        log.debug("Fetching bugs with status={} and severity={}", status, severity);

        List<Bug> bugs;
        if (status != null && severity != null) {
            bugs = bugRepository.findByStatusOrderByReportedAtDesc(status).stream()
                    .filter(b -> b.getSeverity() == severity)
                    .collect(Collectors.toList());
        } else if (status != null) {
            bugs = bugRepository.findByStatusOrderByReportedAtDesc(status);
        } else if (severity != null) {
            bugs = bugRepository.findBySeverityOrderByReportedAtDesc(severity);
        } else {
            bugs = bugRepository.findAllByOrderByReportedAtDesc();
        }

        return bugs.stream()
                .map(BugResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Retrieve single bug by ID.
     */
    @Transactional(readOnly = true)
    public BugResponseDto getBugById(Long id) {
        return BugResponseDto.fromEntity(findEntityById(id));
    }

    /**
     * Report a new defect / bug ticket.
     */
    public BugResponseDto createBug(BugRequestDto requestDto) {
        log.info("Reporting new bug: '{}'", requestDto.getTitle());

        TestCase testCase = null;
        if (requestDto.getTestCaseId() != null) {
            testCase = testCaseRepository.findById(requestDto.getTestCaseId())
                    .orElseThrow(() -> new ResourceNotFoundException("TestCase", requestDto.getTestCaseId()));
        }

        Bug bug = new Bug(
                testCase,
                requestDto.getTitle().trim(),
                requestDto.getDescription().trim(),
                requestDto.getSeverity(),
                requestDto.getReportedBy().trim()
        );

        if (requestDto.getStatus() != null) {
            bug.setStatus(requestDto.getStatus());
        }

        Bug saved = bugRepository.save(bug);
        log.info("Bug created with ID: {}", saved.getId());
        return BugResponseDto.fromEntity(saved);
    }

    /**
     * Update an existing bug ticket (status transition, severity, description).
     */
    public BugResponseDto updateBug(Long id, BugRequestDto requestDto) {
        log.info("Updating bug ID: {}", id);
        Bug bug = findEntityById(id);

        if (requestDto.getTestCaseId() != null) {
            TestCase testCase = testCaseRepository.findById(requestDto.getTestCaseId())
                    .orElseThrow(() -> new ResourceNotFoundException("TestCase", requestDto.getTestCaseId()));
            bug.setTestCase(testCase);
        } else {
            bug.setTestCase(null);
        }

        bug.setTitle(requestDto.getTitle().trim());
        bug.setDescription(requestDto.getDescription().trim());
        bug.setSeverity(requestDto.getSeverity());
        if (requestDto.getStatus() != null) {
            bug.setStatus(requestDto.getStatus());
        }
        if (requestDto.getReportedBy() != null && !requestDto.getReportedBy().trim().isEmpty()) {
            bug.setReportedBy(requestDto.getReportedBy().trim());
        }

        Bug updated = bugRepository.save(bug);
        log.info("Bug ID: {} updated successfully", updated.getId());
        return BugResponseDto.fromEntity(updated);
    }

    /**
     * Delete a bug by ID.
     */
    public void deleteBug(Long id) {
        log.info("Deleting bug ID: {}", id);
        Bug bug = findEntityById(id);
        bugRepository.delete(bug);
        log.info("Bug ID: {} deleted successfully", id);
    }

    /**
     * Get all bugs linked to a specific test case.
     */
    @Transactional(readOnly = true)
    public List<BugResponseDto> getBugsByTestCase(Long testCaseId) {
        if (!testCaseRepository.existsById(testCaseId)) {
            throw new ResourceNotFoundException("TestCase", testCaseId);
        }

        return bugRepository.findByTestCaseIdOrderByReportedAtDesc(testCaseId).stream()
                .map(BugResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    private Bug findEntityById(Long id) {
        return bugRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bug", id));
    }
}
