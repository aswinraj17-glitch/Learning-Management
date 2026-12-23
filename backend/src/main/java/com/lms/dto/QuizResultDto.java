package com.lms.dto;

import java.time.LocalDateTime;

public class QuizResultDto {

    private Long attemptId;
    private Long courseId;
    private String courseTitle;
    private Long learnerId;
    private String learnerName;
    private int score;
    private int totalMarks;
    private double percentage;
    private LocalDateTime attemptedAt;

    public QuizResultDto(Long attemptId, Long courseId, String courseTitle,
                         Long learnerId, String learnerName,
                         int score, int totalMarks, double percentage, LocalDateTime attemptedAt) {
        this.attemptId = attemptId;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.learnerId = learnerId;
        this.learnerName = learnerName;
        this.score = score;
        this.totalMarks = totalMarks;
        this.percentage = percentage;
        this.attemptedAt = attemptedAt;
    }

    public Long getAttemptId() { return attemptId; }
    public Long getCourseId() { return courseId; }
    public String getCourseTitle() { return courseTitle; }
    public Long getLearnerId() { return learnerId; }
    public String getLearnerName() { return learnerName; }
    public int getScore() { return score; }
    public int getTotalMarks() { return totalMarks; }
    public double getPercentage() { return percentage; }
    public LocalDateTime getAttemptedAt() { return attemptedAt; }
}
