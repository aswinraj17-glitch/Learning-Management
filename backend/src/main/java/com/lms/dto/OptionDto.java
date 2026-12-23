package com.lms.dto;

public class OptionDto {

    private Long id;
    private String optionText;
    private Boolean isCorrect;

    public OptionDto(Long id, String optionText, Boolean isCorrect) {
        this.id = id;
        this.optionText = optionText;
        this.isCorrect = isCorrect;
    }

    public Long getId() { return id; }
    public String getOptionText() { return optionText; }
    public Boolean getIsCorrect() { return isCorrect; }
}
