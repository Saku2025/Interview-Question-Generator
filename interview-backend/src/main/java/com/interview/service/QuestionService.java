package com.interview.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.dto.QuestionRequest;
import com.interview.dto.QuestionResponse;
import com.interview.entity.Question;
import com.interview.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionService {

    private final GeminiService geminiService;
    private final QuestionRepository questionRepository;
    private final ObjectMapper mapper = new ObjectMapper();

    public QuestionService(GeminiService geminiService,
                           QuestionRepository questionRepository) {
        this.geminiService = geminiService;
        this.questionRepository = questionRepository;
    }

    public QuestionResponse generateQuestions(QuestionRequest request) {

        validateRequest(request);

        String jsonResponse = geminiService.generateQuestions(
                request.getJobRole(),
                request.getTopic(),
                request.getDifficulty(),
                request.isIncludeSampleAnswers(),
                request.getTemperature()
        );

        return parseSaveAndRespond(jsonResponse, request);
    }

    private QuestionResponse parseSaveAndRespond(String json,
                                                 QuestionRequest request) {

        try {
            JsonNode root = mapper.readTree(json);
            JsonNode questionsNode = root.path("questions");

            List<QuestionResponse.QuestionItem> technical = new ArrayList<>();
            List<QuestionResponse.QuestionItem> behavioral = new ArrayList<>();

            // TECHNICAL
            for (JsonNode q : questionsNode.path("technical")) {
                String question = q.path("question").asText();
                String answer = q.path("answer").asText();

                technical.add(new QuestionResponse.QuestionItem(
                        question, answer, "TECHNICAL"
                ));

                saveQuestion(request, question, answer, "TECHNICAL");
            }

            // BEHAVIORAL
            for (JsonNode q : questionsNode.path("behavioral")) {
                String question = q.path("question").asText();
                String answer = q.path("answer").asText();

                behavioral.add(new QuestionResponse.QuestionItem(
                        question, answer, "BEHAVIORAL"
                ));

                saveQuestion(request, question, answer, "BEHAVIORAL");
            }

            return new QuestionResponse(
                    technical,
                    behavioral,
                    request.getJobRole(),
                    request.getTopic(),
                    request.getDifficulty()
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Gemini response", e);
        }
    }

    private void saveQuestion(QuestionRequest request,
                              String questionText,
                              String answer,
                              String type) {

        Question q = new Question();
        q.setJobRole(request.getJobRole());
        q.setTopic(request.getTopic());
        q.setDifficulty(request.getDifficulty());
        q.setQuestionText(questionText);
        q.setSampleAnswer(answer);
        q.setType(type);

        questionRepository.save(q);
    }

    private void validateRequest(QuestionRequest request) {

        if (request.getJobRole() == null || request.getJobRole().isBlank()) {
            throw new IllegalArgumentException("Job role is required");
        }
        if (request.getTopic() == null || request.getTopic().isBlank()) {
            throw new IllegalArgumentException("Topic is required");
        }
        if (request.getDifficulty() == null || request.getDifficulty().isBlank()) {
            throw new IllegalArgumentException("Difficulty is required");
        }
    }
}
