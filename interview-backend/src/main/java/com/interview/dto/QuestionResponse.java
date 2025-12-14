package com.interview.dto;

import java.util.List;

public class QuestionResponse {
    private List<QuestionItem> technicalQuestions;
    private List<QuestionItem> behavioralQuestions;
    private String jobRole;
    private String topic;
    private String difficulty;
    private long generatedAt;

    public QuestionResponse() {}

    public QuestionResponse(List<QuestionItem> technical, List<QuestionItem> behavioral,
                            String jobRole, String topic, String difficulty) {
        this.technicalQuestions = technical;
        this.behavioralQuestions = behavioral;
        this.jobRole = jobRole;
        this.topic = topic;
        this.difficulty = difficulty;
        this.generatedAt = System.currentTimeMillis();
    }

    // QuestionItem inner class
    public static class QuestionItem {
        public String question;
        public String sampleAnswer;
        public String type;

        public QuestionItem() {}

        public QuestionItem(String question, String sampleAnswer, String type) {
            this.question = question;
            this.sampleAnswer = sampleAnswer;
            this.type = type;
        }

        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }

        public String getSampleAnswer() { return sampleAnswer; }
        public void setSampleAnswer(String sampleAnswer) { this.sampleAnswer = sampleAnswer; }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }

    // Getters and Setters
    public List<QuestionItem> getTechnicalQuestions() { return technicalQuestions; }
    public void setTechnicalQuestions(List<QuestionItem> technicalQuestions) {
        this.technicalQuestions = technicalQuestions;
    }

    public List<QuestionItem> getBehavioralQuestions() { return behavioralQuestions; }
    public void setBehavioralQuestions(List<QuestionItem> behavioralQuestions) {
        this.behavioralQuestions = behavioralQuestions;
    }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public long getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(long generatedAt) { this.generatedAt = generatedAt; }
}
