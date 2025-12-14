package com.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;

public class QuestionRequest {
    @NotBlank(message = "Job role is required")
    private String jobRole;

    @NotBlank(message = "Topic is required")
    private String topic;

    @NotBlank(message = "Difficulty is required")
    private String difficulty;

    private boolean includeSampleAnswers = false;

    @DecimalMin(value = "0.0")
    @DecimalMax(value = "1.0")
    private double temperature = 0.7;

    // Constructors
    public QuestionRequest() {}

    public QuestionRequest(String jobRole, String topic, String difficulty) {
        this.jobRole = jobRole;
        this.topic = topic;
        this.difficulty = difficulty;
    }

    // Getters and Setters
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public boolean isIncludeSampleAnswers() { return includeSampleAnswers; }
    public void setIncludeSampleAnswers(boolean includeSampleAnswers) {
        this.includeSampleAnswers = includeSampleAnswers;
    }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
}