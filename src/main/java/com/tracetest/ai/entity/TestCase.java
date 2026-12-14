package com.tracetest.ai.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a Test Case definition.
 * Models all attributes required to document, execute, and verify a test.
 */
@Entity
@Table(name = "test_cases")
public class TestCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, length = 80)
    private String moduleName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TestType testType = TestType.UNIT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TestPriority priority = TestPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TestStatus status = TestStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String testSteps;

    @Column(columnDefinition = "TEXT")
    private String expectedResult;

    @Column(columnDefinition = "TEXT")
    private String actualResult;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "testCase", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("executedAt DESC")
    private List<TestExecution> executions = new ArrayList<>();

    @OneToMany(mappedBy = "testCase", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @OrderBy("reportedAt DESC")
    private List<Bug> bugs = new ArrayList<>();

    // Default constructor required by JPA
    public TestCase() {
    }

    // Convenience constructor for creating test cases
    public TestCase(String title, String description, String moduleName, TestType testType,
                    TestPriority priority, String testSteps, String expectedResult) {
        this.title = title;
        this.description = description;
        this.moduleName = moduleName;
        this.testType = testType;
        this.priority = priority;
        this.testSteps = testSteps;
        this.expectedResult = expectedResult;
        this.status = TestStatus.PENDING;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = TestStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Helper methods to maintain bidirectional relationship consistency
    public void addExecution(TestExecution execution) {
        executions.add(execution);
        execution.setTestCase(this);
    }

    public void removeExecution(TestExecution execution) {
        executions.remove(execution);
        execution.setTestCase(null);
    }

    public void addBug(Bug bug) {
        bugs.add(bug);
        bug.setTestCase(this);
    }

    // Standard Getters and Setters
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

    public List<TestExecution> getExecutions() {
        return executions;
    }

    public void setExecutions(List<TestExecution> executions) {
        this.executions = executions;
    }

    public List<Bug> getBugs() {
        return bugs;
    }

    public void setBugs(List<Bug> bugs) {
        this.bugs = bugs;
    }
}
