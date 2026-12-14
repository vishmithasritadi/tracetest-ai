package com.tracetest.ai.dto;

import com.tracetest.ai.entity.ExecutionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Incoming request payload to record a test execution run.
 */
public class ExecutionRequestDto {

    @NotBlank(message = "Executed by is required")
    @Size(max = 100, message = "Executed by cannot exceed 100 characters")
    private String executedBy;

    @NotNull(message = "Execution status is required (PASSED, FAILED, BLOCKED)")
    private ExecutionStatus status;

    @Size(max = 2000, message = "Execution notes cannot exceed 2000 characters")
    private String executionNotes;

    @Size(max = 2000, message = "Actual result cannot exceed 2000 characters")
    private String actualResult;

    public ExecutionRequestDto() {
    }

    public ExecutionRequestDto(String executedBy, ExecutionStatus status, String executionNotes, String actualResult) {
        this.executedBy = executedBy;
        this.status = status;
        this.executionNotes = executionNotes;
        this.actualResult = actualResult;
    }

    // Getters and Setters
    public String getExecutedBy() {
        return executedBy;
    }

    public void setExecutedBy(String executedBy) {
        this.executedBy = executedBy;
    }

    public ExecutionStatus getStatus() {
        return status;
    }

    public void setStatus(ExecutionStatus status) {
        this.status = status;
    }

    public String getExecutionNotes() {
        return executionNotes;
    }

    public void setExecutionNotes(String executionNotes) {
        this.executionNotes = executionNotes;
    }

    public String getActualResult() {
        return actualResult;
    }

    public void setActualResult(String actualResult) {
        this.actualResult = actualResult;
    }
}
