package com.lms.dto;

import jakarta.validation.constraints.NotBlank;

public class ModuleRequest {

    @NotBlank(message = "Module title is required")
    private String title;

    private int orderIndex = 1;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getOrderIndex() { return orderIndex; }
    public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }
}
