package com.interview.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.exception.AiQuotaExceededException;
import com.interview.exception.AiUnavailableException;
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
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    // Tried in order. When a model answers 503 (overloaded) the next one is used.
    private static final List<String> MODELS = List.of(
            "gemini-3.5-flash-lite",
            "gemini-3.1-flash-lite",
            "gemini-3.5-flash"
    );

    public GeminiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String generateQuestions(String jobRole,
                                    String topic,
                                    String difficulty,
                                    boolean includeAnswers,
                                    double temperature) {

        String prompt = buildPrompt(jobRole, topic, difficulty);

        String rawResponse = callGemini(prompt, temperature);

        // 🔍 TEMPORARY: keep this until stable
        log.debug("Raw Gemini response: {}", rawResponse);

        String json = extractJsonSafely(rawResponse);

        // Final JSON validation
        try {
            mapper.readTree(json);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Gemini returned invalid JSON after extraction",
                    e
            );
        }

        return json;
    }

    private String callGemini(String prompt, double temperature) {

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "temperature", temperature,   // ✅ USE PARAM
                        "maxOutputTokens", 2048,
                        "responseMimeType", "application/json"
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Send the key as a header, not in the URL, so it never shows up in request logs.
        headers.set("x-goog-api-key", apiKey);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(body, headers);

        // Gemini answers 503 when a model is briefly overloaded. Go through the
        // model list (twice at most) until one of them answers.
        ResponseEntity<String> response = null;
        attempts:
        for (int round = 1; round <= 2; round++) {
            for (String model : MODELS) {
                log.info("Calling Gemini API ({})", model);
                response = restTemplate.postForEntity(
                        GEMINI_URL.formatted(model), entity, String.class);
                if (response.getStatusCode() != HttpStatus.SERVICE_UNAVAILABLE) {
                    break attempts;
                }
                log.warn("{} is overloaded (503), trying the next model", model);
            }
        }

        if (response.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE) {
            throw new AiUnavailableException(
                    "The AI service is busy right now. Please try again in a minute."
            );
        }

        if (response.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
            throw new AiQuotaExceededException(
                    "AI quota exceeded. Please wait and retry.",
                    60
            );
        }

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException(
                    "Gemini API error: " + response.getStatusCode()
            );
        }

        return response.getBody();
    }

    private String buildPrompt(String jobRole, String topic, String difficulty) {
        return """
You are an interview question generator API.

Return ONLY ONE valid JSON object.
Do NOT include any text before or after the JSON.
Do NOT include markdown or explanations.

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

    /**
     * ✅ SAFE JSON extraction using brace balancing
     */
    private String extractJsonSafely(String geminiResponse) {
        try {
            JsonNode root = mapper.readTree(geminiResponse);

            JsonNode parts = root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts");

            // Gemini may split one answer across several parts, so join them all
            // (skipping "thought" parts, which are not part of the answer).
            StringBuilder joined = new StringBuilder();
            for (JsonNode part : parts) {
                if (part.path("thought").asBoolean(false)) continue;
                joined.append(part.path("text").asText(""));
            }

            if (joined.isEmpty()) {
                throw new RuntimeException("Gemini response missing text");
            }

            String text = joined.toString();

            int braceCount = 0;
            int start = -1;
            int end = -1;

            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);

                if (c == '{') {
                    if (braceCount == 0) start = i;
                    braceCount++;
                } else if (c == '}') {
                    braceCount--;
                    if (braceCount == 0 && start != -1) {
                        end = i;
                        break;
                    }
                }
            }

            if (start == -1 || end == -1) {
                throw new RuntimeException("Could not extract JSON block");
            }

            return text.substring(start, end + 1);

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Gemini response", e);
        }
    }
}
