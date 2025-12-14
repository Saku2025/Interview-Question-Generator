//package com.interview.service;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.*;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//
//import java.util.List;
//import java.util.Map;
//
//@Service
//public class GeminiService {
//
//    private static final Logger log =
//            LoggerFactory.getLogger(GeminiService.class);
//
//    @Value("${gemini.api.key}")
//    private String apiKey;
//
//    private static final String GEMINI_URL =
//            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";
//
//    private final RestTemplate restTemplate = new RestTemplate();
//    private final ObjectMapper mapper = new ObjectMapper();
//
//    public String generateQuestions(String jobRole,
//                                    String topic,
//                                    String difficulty,
//                                    boolean includeAnswers,
//                                    double temperature) {
//
//        String prompt = buildPrompt(jobRole, topic, difficulty);
//
//        String response = callGemini(prompt, temperature);
//        String json = extractJson(response);
//
//        // Final validation
//        try {
//            try {
//                mapper.readTree(json);
//            } catch (Exception e) {
//                throw new RuntimeException(
//                        "Gemini returned truncated or invalid JSON. Increase maxOutputTokens or retry.",
//                        e
//                );
//            }
//
//        } catch (Exception e) {
//            throw new RuntimeException("Gemini returned invalid JSON", e);
//        }
//
//        return json;
//    }
//
//    private String callGemini(String prompt, double temperature) {
//
//        Map<String, Object> body = Map.of(
//                "contents", List.of(
//                        Map.of("parts", List.of(Map.of("text", prompt)))
//                ),
//                "generationConfig", Map.of(
//                        "temperature", temperature,
//                        "maxOutputTokens", 3000
//                )
//        );
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//
//        HttpEntity<Map<String, Object>> entity =
//                new HttpEntity<>(body, headers);
//
//        String url = GEMINI_URL + "?key=" + apiKey;
//
//        log.info("Calling Gemini API");
//        return restTemplate.postForObject(url, entity, String.class);
//    }
//    private String buildPrompt(String jobRole, String topic, String difficulty) {
//
//        return """
//You are an interview question generator API.
//
//Return ONLY valid JSON.
//No markdown.
//No explanation.
//No text before or after JSON.
//
//JSON FORMAT:
//{
//  "role": "%s",
//  "topic": "%s",
//  "difficulty": "%s",
//  "questions": {
//    "technical": [
//      { "id": 1, "question": "string", "answer": "string" }
//    ],
//    "behavioral": [
//      { "id": 1, "question": "string", "answer": "string" }
//    ]
//  }
//}
//
//RULES:
//- Generate exactly 5 technical questions
//- Generate exactly 3 behavioral questions
//- Difficulty must match the provided level
//- Answers must be 1–2 sentences only
//- Do NOT include examples
//
//"""
//                .formatted(jobRole, topic, difficulty);
//    }
//
//
//    private String extractJson(String geminiResponse) {
//        try {
//            JsonNode root = mapper.readTree(geminiResponse);
//
//            JsonNode candidates = root.path("candidates");
//            if (!candidates.isArray() || candidates.isEmpty()) {
//                throw new RuntimeException("Gemini returned no candidates");
//            }
//
//            JsonNode textNode = candidates.get(0)
//                    .path("content")
//                    .path("parts")
//                    .get(0)
//                    .path("text");
//
//            if (textNode.isMissingNode()) {
//                throw new RuntimeException("Gemini response does not contain text");
//            }
//
//            String text = textNode.asText().trim();
//
//            int start = text.indexOf("{");
//            int end = text.lastIndexOf("}");
//
//            if (start == -1 || end == -1) {
//                throw new RuntimeException("No JSON object found inside Gemini text");
//            }
//
//            return text.substring(start, end + 1);
//
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to parse Gemini response", e);
//        }
//    }
//}



package com.interview.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.exception.AiQuotaExceededException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private static final Logger log =
            LoggerFactory.getLogger(GeminiService.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent";

    // ✅ CONSTRUCTOR INJECTION (IMPORTANT)
    public GeminiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String generateQuestions(String jobRole,
                                    String topic,
                                    String difficulty,
                                    boolean includeAnswers,
                                    double temperature) {

        String prompt = buildPrompt(jobRole, topic, difficulty);

        String response = callGemini(prompt, temperature);
        String json = extractJson(response);

        // Validate final JSON
        try {
            mapper.readTree(json);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Gemini returned truncated or invalid JSON. Retry request.",
                    e
            );
        }

        return json;
    }

    private String callGemini(String prompt, double temperature) {

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", prompt)))
                ),
                "generationConfig", Map.of(
                        "temperature", temperature,
                        "maxOutputTokens", 3000
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(body, headers);

        String url = GEMINI_URL + "?key=" + apiKey;

        log.info("Calling Gemini API");

        ResponseEntity<String> response =
                restTemplate.postForEntity(url, entity, String.class);

        if (response.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
            throw new AiQuotaExceededException(
                    "AI quota exceeded. Please wait 1 minute and try again.",
                    60
            );
        }

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Gemini API error");
        }

        return response.getBody();
    }

    private String buildPrompt(String jobRole, String topic, String difficulty) {
        return """
You are an interview question generator API.

Return ONLY valid JSON.
No markdown.
No explanation.
No text before or after JSON.

JSON FORMAT:
{
  "role": "%s",
  "topic": "%s",
  "difficulty": "%s",
  "questions": {
    "technical": [
      { "id": 1, "question": "string", "answer": "string" }
    ],
    "behavioral": [
      { "id": 1, "question": "string", "answer": "string" }
    ]
  }
}

RULES:
- Generate exactly 5 technical questions
- Generate exactly 3 behavioral questions
- Difficulty must match the provided level
- Answers must be 1–2 sentences only
- Do NOT include examples
"""
                .formatted(jobRole, topic, difficulty);
    }

    private String extractJson(String geminiResponse) {
        try {
            JsonNode root = mapper.readTree(geminiResponse);

            JsonNode candidates = root.path("candidates");
            if (!candidates.isArray() || candidates.isEmpty()) {
                throw new RuntimeException("Gemini returned no candidates");
            }

            JsonNode textNode = candidates.get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text");

            if (textNode.isMissingNode()) {
                throw new RuntimeException("Gemini response does not contain text");
            }

            String text = textNode.asText().trim();

            int start = text.indexOf("{");
            int end = text.lastIndexOf("}");

            if (start == -1 || end == -1) {
                throw new RuntimeException("No JSON object found inside Gemini text");
            }

            return text.substring(start, end + 1);

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Gemini response", e);
        }
    }
}
