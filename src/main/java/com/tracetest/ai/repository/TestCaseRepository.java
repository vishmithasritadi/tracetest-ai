package com.tracetest.ai.repository;

import com.tracetest.ai.entity.TestCase;
import com.tracetest.ai.entity.TestPriority;
import com.tracetest.ai.entity.TestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for TestCase entities.
 * Automatically generates standard CRUD operations and derived query methods.
 */
@Repository
public interface TestCaseRepository extends JpaRepository<TestCase, Long> {

    List<TestCase> findAllByOrderByCreatedAtDesc();

    List<TestCase> findByStatusOrderByCreatedAtDesc(TestStatus status);

    List<TestCase> findByModuleNameIgnoreCaseOrderByCreatedAtDesc(String moduleName);

    List<TestCase> findByPriorityOrderByCreatedAtDesc(TestPriority priority);

    List<TestCase> findByStatusAndModuleNameIgnoreCaseOrderByCreatedAtDesc(TestStatus status, String moduleName);

    long countByStatus(TestStatus status);

    @Query("SELECT DISTINCT t.moduleName FROM TestCase t WHERE t.moduleName IS NOT NULL ORDER BY t.moduleName")
    List<String> findDistinctModuleNames();
}
