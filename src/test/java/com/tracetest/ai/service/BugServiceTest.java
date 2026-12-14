package com.tracetest.ai.service;

import com.tracetest.ai.dto.BugRequestDto;
import com.tracetest.ai.dto.BugResponseDto;
import com.tracetest.ai.entity.*;
import com.tracetest.ai.repository.BugRepository;
import com.tracetest.ai.repository.TestCaseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BugServiceTest {

    @Autowired
    private BugService bugService;

    @Autowired
    private TestCaseRepository testCaseRepository;

    @Autowired
    private BugRepository bugRepository;

    @Test
    @DisplayName("Creating bug linked to test case should persist and be retrievable")
    void createBugLinkedToTestCase() {
        TestCase tc = testCaseRepository.save(new TestCase(
                "Login Test", "Desc", "Auth", TestType.UNIT, TestPriority.HIGH, "Step", "Expect"
        ));

        BugRequestDto dto = new BugRequestDto(
                tc.getId(),
                "Memory leak in session store",
                "High heap utilization observed during load tests",
                BugSeverity.CRITICAL,
                "Performance Engineer"
        );

        BugResponseDto created = bugService.createBug(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getTitle()).isEqualTo("Memory leak in session store");
        assertThat(created.getStatus()).isEqualTo(BugStatus.OPEN);
        assertThat(created.getTestCaseId()).isEqualTo(tc.getId());

        List<BugResponseDto> bugsForTc = bugService.getBugsByTestCase(tc.getId());
        assertThat(bugsForTc).hasSize(1);
    }

    @Test
    @DisplayName("Updating bug status to RESOLVED should set resolvedAt timestamp")
    void updatingBugStatusToResolvedSetsResolvedAt() {
        Bug bug = new Bug(null, "Typo on landing page", "Spelling error in header", BugSeverity.LOW, "Editor");
        bug = bugRepository.save(bug);

        BugRequestDto updateDto = new BugRequestDto(
                null,
                "Typo on landing page",
                "Spelling error in header",
                BugSeverity.LOW,
                "Editor"
        );
        updateDto.setStatus(BugStatus.RESOLVED);

        BugResponseDto updated = bugService.updateBug(bug.getId(), updateDto);

        assertThat(updated.getStatus()).isEqualTo(BugStatus.RESOLVED);
        assertThat(updated.getResolvedAt()).isNotNull();
    }
}
