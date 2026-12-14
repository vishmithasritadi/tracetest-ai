package com.tracetest.ai.repository;

import com.tracetest.ai.entity.Bug;
import com.tracetest.ai.entity.BugSeverity;
import com.tracetest.ai.entity.BugStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for Bug entities.
 */
@Repository
public interface BugRepository extends JpaRepository<Bug, Long> {

    List<Bug> findAllByOrderByReportedAtDesc();

    List<Bug> findByStatusOrderByReportedAtDesc(BugStatus status);

    List<Bug> findBySeverityOrderByReportedAtDesc(BugSeverity severity);

    List<Bug> findByTestCaseIdOrderByReportedAtDesc(Long testCaseId);

    long countByStatus(BugStatus status);

    long countBySeverity(BugSeverity severity);
}
