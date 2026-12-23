package com.lms.dto;

public class LessonDto {

    private Long id;
    private String title;
    private String content;
    private String videoUrl;
    private int orderIndex;
    private Long moduleId;

    public LessonDto(Long id, String title, String content, String videoUrl, int orderIndex, Long moduleId) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.videoUrl = videoUrl;
        this.orderIndex = orderIndex;
        this.moduleId = moduleId;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getVideoUrl() { return videoUrl; }
    public int getOrderIndex() { return orderIndex; }
    public Long getModuleId() { return moduleId; }
}
