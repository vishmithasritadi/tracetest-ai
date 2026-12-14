package com.tracetest.ai.dto;

import com.tracetest.ai.entity.ExecutionStatus;
import com.tracetest.ai.entity.TestExecution;

import java.time.LocalDateTime;

/**
 * Outgoing DTO representing a historical test execution run.
 */
public class TestExecutionResponseDto {

    private Long id;
    private Long testCaseId;
    private String testCaseTitle;
    private String executedBy;
    private ExecutionStatus executionStatus;
    private String executionNotes;
    private LocalDateTime executedAt;

    public TestExecutionResponseDto() {
    }

    public static TestExecutionResponseDto fromEntity(TestExecution execution) {
        if (execution == null) {
            return null;
        }
        TestExecutionResponseDto dto = new TestExecutionResponseDto();
        dto.setId(execution.getId());
        if (execution.getTestCase() != null) {
            dto.setTestCaseId(execution.getTestCase().getId());
            dto.setTestCaseTitle(execution.getTestCase().getTitle());
        }
        dto.setExecutedBy(execution.getExecutedBy());
        dto.setExecutionStatus(execution.getExecutionStatus());
        dto.setExecutionNotes(execution.getExecutionNotes());
        dto.setExecutedAt(execution.getExecutedAt());
        return dto;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(Long testCaseId) {
        this.testCaseId = testCaseId;
    }

    public String getTestCaseTitle() {
        return testCaseTitle;
    }

    public void setTestCaseTitle(String testCaseTitle) {
        this.testCaseTitle = testCaseTitle;
    }

    public String getExecutedBy() {
        return executedBy;
    }

    public void setExecutedBy(String executedBy) {
        this.executedBy = executedBy;
    }

    public ExecutionStatus getExecutionStatus() {
        return executionStatus;
    }

    public void setExecutionStatus(ExecutionStatus executionStatus) {
        this.executionStatus = executionStatus;
    }

    public String getExecutionNotes() {
        return executionNotes;
    }

    public void setExecutionNotes(String executionNotes) {
        this.executionNotes = executionNotes;
    }

    public LocalDateTime getExecutedAt() {
        return executedAt;
    }

    public void setExecutedAt(LocalDateTime executedAt) {
        this.executedAt = executedAt;
    }
}
