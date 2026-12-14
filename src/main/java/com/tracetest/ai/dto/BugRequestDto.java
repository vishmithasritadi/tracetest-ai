package com.tracetest.ai.dto;

import com.tracetest.ai.entity.BugSeverity;
import com.tracetest.ai.entity.BugStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Incoming request payload to report or update a bug/defect.
 */
public class BugRequestDto {

    private Long testCaseId; // optional link to a TestCase

    @NotBlank(message = "Bug title is required")
    @Size(max = 150, message = "Bug title cannot exceed 150 characters")
    private String title;

    @NotBlank(message = "Bug description is required")
    @Size(max = 3000, message = "Bug description cannot exceed 3000 characters")
    private String description;

    @NotNull(message = "Bug severity is required (LOW, MEDIUM, HIGH, CRITICAL)")
    private BugSeverity severity;

    private BugStatus status;

    @NotBlank(message = "Reported by name is required")
    @Size(max = 100, message = "Reported by name cannot exceed 100 characters")
    private String reportedBy;

    public BugRequestDto() {
    }

    public BugRequestDto(Long testCaseId, String title, String description, BugSeverity severity, String reportedBy) {
        this.testCaseId = testCaseId;
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.reportedBy = reportedBy;
    }

    // Getters and Setters
    public Long getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(Long testCaseId) {
        this.testCaseId = testCaseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BugSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(BugSeverity severity) {
        this.severity = severity;
    }

    public BugStatus getStatus() {
        return status;
    }

    public void setStatus(BugStatus status) {
        this.status = status;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }
}
