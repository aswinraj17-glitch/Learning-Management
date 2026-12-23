package com.lms.dto;

import java.util.List;

public class ModuleDto {

    private Long id;
    private String title;
    private int orderIndex;
    private Long courseId;
    private List<LessonDto> lessons;

    public ModuleDto(Long id, String title, int orderIndex, Long courseId, List<LessonDto> lessons) {
        this.id = id;
        this.title = title;
        this.orderIndex = orderIndex;
        this.courseId = courseId;
        this.lessons = lessons;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public int getOrderIndex() { return orderIndex; }
    public Long getCourseId() { return courseId; }
    public List<LessonDto> getLessons() { return lessons; }
}
