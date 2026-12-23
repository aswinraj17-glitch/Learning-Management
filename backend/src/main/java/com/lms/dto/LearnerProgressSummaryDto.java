package com.lms.dto;

public class LearnerProgressSummaryDto {

    private Long learnerId;
    private String learnerName;
    private String learnerEmail;
    private Long courseId;
    private String courseTitle;
    private long totalLessons;
    private long completedLessons;
    private double completionPercentage;

    public LearnerProgressSummaryDto(Long learnerId, String learnerName, String learnerEmail,
                                     Long courseId, String courseTitle,
                                     long totalLessons, long completedLessons, double completionPercentage) {
        this.learnerId = learnerId;
        this.learnerName = learnerName;
        this.learnerEmail = learnerEmail;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.totalLessons = totalLessons;
        this.completedLessons = completedLessons;
        this.completionPercentage = completionPercentage;
    }

    public Long getLearnerId() { return learnerId; }
    public String getLearnerName() { return learnerName; }
    public String getLearnerEmail() { return learnerEmail; }
    public Long getCourseId() { return courseId; }
    public String getCourseTitle() { return courseTitle; }
    public long getTotalLessons() { return totalLessons; }
    public long getCompletedLessons() { return completedLessons; }
    public double getCompletionPercentage() { return completionPercentage; }
}
