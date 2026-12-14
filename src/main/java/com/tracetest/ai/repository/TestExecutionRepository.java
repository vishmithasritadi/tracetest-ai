package com.tracetest.ai.repository;

import com.tracetest.ai.entity.ExecutionStatus;
import com.tracetest.ai.entity.TestExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for TestExecution audit records.
 */
@Repository
public interface TestExecutionRepository extends JpaRepository<TestExecution, Long> {

    List<TestExecution> findByTestCaseIdOrderByExecutedAtDesc(Long testCaseId);

    List<TestExecution> findTop10ByOrderByExecutedAtDesc();

    long countByExecutionStatus(ExecutionStatus executionStatus);
}
