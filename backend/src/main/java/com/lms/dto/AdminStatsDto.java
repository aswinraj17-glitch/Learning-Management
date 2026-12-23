package com.lms.dto;

public class AdminStatsDto {

    private long totalUsers;
    private long activeUsers;
    private long totalInstructors;
    private long totalLearners;
    private long totalEvaluators;

    public AdminStatsDto(long totalUsers, long activeUsers, long totalInstructors, long totalLearners, long totalEvaluators) {
        this.totalUsers = totalUsers;
        this.activeUsers = activeUsers;
        this.totalInstructors = totalInstructors;
        this.totalLearners = totalLearners;
        this.totalEvaluators = totalEvaluators;
    }

    public long getTotalUsers() { return totalUsers; }
    public long getActiveUsers() { return activeUsers; }
    public long getTotalInstructors() { return totalInstructors; }
    public long getTotalLearners() { return totalLearners; }
    public long getTotalEvaluators() { return totalEvaluators; }
}
