package com.tracetest.ai.dto;

import com.tracetest.ai.entity.Bug;
import com.tracetest.ai.entity.BugSeverity;
import com.tracetest.ai.entity.BugStatus;

import java.time.LocalDateTime;

/**
 * Outgoing DTO representing a Bug record.
 */
public class BugResponseDto {

    private Long id;
    private Long testCaseId;
    private String testCaseTitle;
    private String title;
    private String description;
    private BugSeverity severity;
    private BugStatus status;
    private String reportedBy;
    private LocalDateTime reportedAt;
    private LocalDateTime resolvedAt;

    public BugResponseDto() {
    }

    public static BugResponseDto fromEntity(Bug bug) {
        if (bug == null) {
            return null;
        }
        BugResponseDto dto = new BugResponseDto();
        dto.setId(bug.getId());
        if (bug.getTestCase() != null) {
            dto.setTestCaseId(bug.getTestCase().getId());
            dto.setTestCaseTitle(bug.getTestCase().getTitle());
        }
        dto.setTitle(bug.getTitle());
        dto.setDescription(bug.getDescription());
        dto.setSeverity(bug.getSeverity());
        dto.setStatus(bug.getStatus());
        dto.setReportedBy(bug.getReportedBy());
        dto.setReportedAt(bug.getReportedAt());
        dto.setResolvedAt(bug.getResolvedAt());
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

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public void setReportedAt(LocalDateTime reportedAt) {
        this.reportedAt = reportedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
