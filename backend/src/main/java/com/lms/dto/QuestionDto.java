package com.lms.dto;

import java.util.List;

public class QuestionDto {

    private Long id;
    private Long courseId;
    private String questionText;
    private int marks;
    private List<OptionDto> options;

    public QuestionDto(Long id, Long courseId, String questionText, int marks, List<OptionDto> options) {
        this.id = id;
        this.courseId = courseId;
        this.questionText = questionText;
        this.marks = marks;
        this.options = options;
    }

    public Long getId() { return id; }
    public Long getCourseId() { return courseId; }
    public String getQuestionText() { return questionText; }
    public int getMarks() { return marks; }
    public List<OptionDto> getOptions() { return options; }
}
