package com.lms.dto;

public class CourseAssessmentSummaryDto {

    private Long courseId;
    private String courseTitle;
    private String instructorName;
    private int totalQuestions;
    private int totalAttempts;
    private double averagePercentage;

    public CourseAssessmentSummaryDto(Long courseId, String courseTitle, String instructorName,
                                      int totalQuestions, int totalAttempts, double averagePercentage) {
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.instructorName = instructorName;
        this.totalQuestions = totalQuestions;
        this.totalAttempts = totalAttempts;
        this.averagePercentage = averagePercentage;
    }

    public Long getCourseId() { return courseId; }
    public String getCourseTitle() { return courseTitle; }
    public String getInstructorName() { return instructorName; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getTotalAttempts() { return totalAttempts; }
    public double getAveragePercentage() { return averagePercentage; }
}
