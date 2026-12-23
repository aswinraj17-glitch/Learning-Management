package com.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class LessonRequest {

    @NotBlank(message = "Lesson title is required")
    private String title;

    private String content;
    private String videoUrl;
    private int orderIndex = 1;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public int getOrderIndex() { return orderIndex; }
    public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }
}
