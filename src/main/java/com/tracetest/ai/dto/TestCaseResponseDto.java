package com.tracetest.ai.dto;

import com.tracetest.ai.entity.TestCase;
import com.tracetest.ai.entity.TestPriority;
import com.tracetest.ai.entity.TestStatus;
import com.tracetest.ai.entity.TestType;

import java.time.LocalDateTime;

/**
 * Outgoing DTO returned to clients representing a TestCase.
 * Decouples internal database entities from external API representation.
 */
public class TestCaseResponseDto {

    private Long id;
    private String title;
    private String description;
    private String moduleName;
    private TestType testType;
    private TestPriority priority;
    private TestStatus status;
    private String testSteps;
    private String expectedResult;
    private String actualResult;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int executionCount;
    private int bugCount;

    public TestCaseResponseDto() {
    }

    public static TestCaseResponseDto fromEntity(TestCase testCase) {
        if (testCase == null) {
            return null;
        }
        TestCaseResponseDto dto = new TestCaseResponseDto();
        dto.setId(testCase.getId());
        dto.setTitle(testCase.getTitle());
        dto.setDescription(testCase.getDescription());
        dto.setModuleName(testCase.getModuleName());
        dto.setTestType(testCase.getTestType());
        dto.setPriority(testCase.getPriority());
        dto.setStatus(testCase.getStatus());
        dto.setTestSteps(testCase.getTestSteps());
        dto.setExpectedResult(testCase.getExpectedResult());
        dto.setActualResult(testCase.getActualResult());
        dto.setCreatedAt(testCase.getCreatedAt());
        dto.setUpdatedAt(testCase.getUpdatedAt());
        dto.setExecutionCount(testCase.getExecutions() != null ? testCase.getExecutions().size() : 0);
        dto.setBugCount(testCase.getBugs() != null ? testCase.getBugs().size() : 0);
        return dto;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public TestType getTestType() {
        return testType;
    }

    public void setTestType(TestType testType) {
        this.testType = testType;
    }

    public TestPriority getPriority() {
        return priority;
    }

    public void setPriority(TestPriority priority) {
        this.priority = priority;
    }

    public TestStatus getStatus() {
        return status;
    }

    public void setStatus(TestStatus status) {
        this.status = status;
    }

    public String getTestSteps() {
        return testSteps;
    }

    public void setTestSteps(String testSteps) {
        this.testSteps = testSteps;
    }

    public String getExpectedResult() {
        return expectedResult;
    }

    public void setExpectedResult(String expectedResult) {
        this.expectedResult = expectedResult;
    }

    public String getActualResult() {
        return actualResult;
    }

    public void setActualResult(String actualResult) {
        this.actualResult = actualResult;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getExecutionCount() {
        return executionCount;
    }

    public void setExecutionCount(int executionCount) {
        this.executionCount = executionCount;
    }

    public int getBugCount() {
        return bugCount;
    }

    public void setBugCount(int bugCount) {
        this.bugCount = bugCount;
    }
}
