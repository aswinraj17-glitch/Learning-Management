package com.lms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class QuestionRequest {

    @NotBlank(message = "Question text is required")
    private String questionText;

    private int marks = 1;

    @NotEmpty(message = "At least two options are required")
    private List<OptionItem> options;

    public static class OptionItem {
        @NotBlank(message = "Option text is required")
        private String optionText;
        private boolean correct;

        public String getOptionText() { return optionText; }
        public void setOptionText(String optionText) { this.optionText = optionText; }
        public boolean isCorrect() { return correct; }
        public void setCorrect(boolean correct) { this.correct = correct; }
    }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public int getMarks() { return marks; }
    public void setMarks(int marks) { this.marks = marks; }
    public List<OptionItem> getOptions() { return options; }
    public void setOptions(List<OptionItem> options) { this.options = options; }
}
