package com.lms.dto;

import java.time.LocalDateTime;

public class CourseDto {

    private Long id;
    private String title;
    private String description;
    private String category;
    private String status;
    private Long instructorId;
    private String instructorName;
    private LocalDateTime createdAt;

    public CourseDto(Long id, String title, String description, String category,
                     String status, Long instructorId, String instructorName, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.status = status;
        this.instructorId = instructorId;
        this.instructorName = instructorName;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getStatus() { return status; }
    public Long getInstructorId() { return instructorId; }
    public String getInstructorName() { return instructorName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
