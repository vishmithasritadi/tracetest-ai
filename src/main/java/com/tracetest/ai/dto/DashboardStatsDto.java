package com.tracetest.ai.dto;

import java.util.Map;

/**
 * Calculated metrics for the analytical dashboard.
 * Aggregates test counts, pass rates, bug severities, and module distributions.
 */
public class DashboardStatsDto {

    private long totalTestCases;
    private long passedTestCases;
    private long failedTestCases;
    private long pendingTestCases;
    private double passRatePercentage;

    private long totalBugs;
    private long openBugs;
    private long inProgressBugs;
    private long resolvedBugs;
    private long criticalBugs;

    private long totalExecutions;
    private Map<String, Long> moduleStats;
    private Map<String, Long> priorityStats;

    public DashboardStatsDto() {
    }

    // Getters and Setters
    public long getTotalTestCases() {
        return totalTestCases;
    }

    public void setTotalTestCases(long totalTestCases) {
        this.totalTestCases = totalTestCases;
    }

    public long getPassedTestCases() {
        return passedTestCases;
    }

    public void setPassedTestCases(long passedTestCases) {
        this.passedTestCases = passedTestCases;
    }

    public long getFailedTestCases() {
        return failedTestCases;
    }

    public void setFailedTestCases(long failedTestCases) {
        this.failedTestCases = failedTestCases;
    }

    public long getPendingTestCases() {
        return pendingTestCases;
    }

    public void setPendingTestCases(long pendingTestCases) {
        this.pendingTestCases = pendingTestCases;
    }

    public double getPassRatePercentage() {
        return passRatePercentage;
    }

    public void setPassRatePercentage(double passRatePercentage) {
        this.passRatePercentage = passRatePercentage;
    }

    public long getTotalBugs() {
        return totalBugs;
    }

    public void setTotalBugs(long totalBugs) {
        this.totalBugs = totalBugs;
    }

    public long getOpenBugs() {
        return openBugs;
    }

    public void setOpenBugs(long openBugs) {
        this.openBugs = openBugs;
    }

    public long getInProgressBugs() {
        return inProgressBugs;
    }

    public void setInProgressBugs(long inProgressBugs) {
        this.inProgressBugs = inProgressBugs;
    }

    public long getResolvedBugs() {
        return resolvedBugs;
    }

    public void setResolvedBugs(long resolvedBugs) {
        this.resolvedBugs = resolvedBugs;
    }

    public long getCriticalBugs() {
        return criticalBugs;
    }

    public void setCriticalBugs(long criticalBugs) {
        this.criticalBugs = criticalBugs;
    }

    public long getTotalExecutions() {
        return totalExecutions;
    }

    public void setTotalExecutions(long totalExecutions) {
        this.totalExecutions = totalExecutions;
    }

    public Map<String, Long> getModuleStats() {
        return moduleStats;
    }

    public void setModuleStats(Map<String, Long> moduleStats) {
        this.moduleStats = moduleStats;
    }

    public Map<String, Long> getPriorityStats() {
        return priorityStats;
    }

    public void setPriorityStats(Map<String, Long> priorityStats) {
        this.priorityStats = priorityStats;
    }
}
