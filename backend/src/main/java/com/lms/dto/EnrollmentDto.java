package com.lms.dto;

import java.time.LocalDateTime;

public class EnrollmentDto {

    private Long id;
    private Long learnerId;
    private String learnerName;
    private String learnerEmail;
    private Long courseId;
    private String courseTitle;
    private String courseCategory;
    private String instructorName;
    private LocalDateTime enrolledAt;

    public EnrollmentDto(Long id, Long learnerId, String learnerName, String learnerEmail,
                         Long courseId, String courseTitle, String courseCategory,
                         String instructorName, LocalDateTime enrolledAt) {
        this.id = id;
        this.learnerId = learnerId;
        this.learnerName = learnerName;
        this.learnerEmail = learnerEmail;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.courseCategory = courseCategory;
        this.instructorName = instructorName;
        this.enrolledAt = enrolledAt;
    }

    public Long getId() { return id; }
    public Long getLearnerId() { return learnerId; }
    public String getLearnerName() { return learnerName; }
    public String getLearnerEmail() { return learnerEmail; }
    public Long getCourseId() { return courseId; }
    public String getCourseTitle() { return courseTitle; }
    public String getCourseCategory() { return courseCategory; }
    public String getInstructorName() { return instructorName; }
    public LocalDateTime getEnrolledAt() { return enrolledAt; }
}
