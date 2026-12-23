package com.lms.dto;

import java.util.List;

public class CourseProgressDto {

    private Long courseId;
    private long totalLessons;
    private long completedLessons;
    private double completionPercentage;
    private List<Long> completedLessonIds;

    public CourseProgressDto(Long courseId, long totalLessons, long completedLessons,
                             double completionPercentage, List<Long> completedLessonIds) {
        this.courseId = courseId;
        this.totalLessons = totalLessons;
        this.completedLessons = completedLessons;
        this.completionPercentage = completionPercentage;
        this.completedLessonIds = completedLessonIds;
    }

    public Long getCourseId() { return courseId; }
    public long getTotalLessons() { return totalLessons; }
    public long getCompletedLessons() { return completedLessons; }
    public double getCompletionPercentage() { return completionPercentage; }
    public List<Long> getCompletedLessonIds() { return completedLessonIds; }
}
