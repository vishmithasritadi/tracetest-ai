package com.tracetest.ai.dto;

import com.tracetest.ai.entity.TestPriority;
import com.tracetest.ai.entity.TestStatus;
import com.tracetest.ai.entity.TestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Incoming DTO payload for creating or updating a TestCase.
 * Encapsulates validation annotations to keep invalid requests from reaching the service layer.
 */
public class TestCaseRequestDto {

    @NotBlank(message = "Title is required and cannot be blank")
    @Size(max = 150, message = "Title cannot exceed 150 characters")
    private String title;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    @NotBlank(message = "Module name is required")
    @Size(max = 80, message = "Module name cannot exceed 80 characters")
    private String moduleName;

    @NotNull(message = "Test type is required (UNIT, INTEGRATION, SYSTEM, UI, SMOKE, REGRESSION)")
    private TestType testType;

    @NotNull(message = "Priority is required (LOW, MEDIUM, HIGH, CRITICAL)")
    private TestPriority priority;

    private TestStatus status;

    private String testSteps;

    private String expectedResult;

    private String actualResult;

    public TestCaseRequestDto() {
    }

    public TestCaseRequestDto(String title, String description, String moduleName, TestType testType,
                              TestPriority priority, String testSteps, String expectedResult) {
        this.title = title;
        this.description = description;
        this.moduleName = moduleName;
        this.testType = testType;
        this.priority = priority;
        this.testSteps = testSteps;
        this.expectedResult = expectedResult;
    }

    // Getters and Setters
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
}
