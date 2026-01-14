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

    // ⚠️ Keep this model ONLY if it works for your key
    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent";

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
                        "maxOutputTokens", 800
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

            JsonNode textNode = root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text");

            if (textNode.isMissingNode()) {
                throw new RuntimeException("Gemini response missing text");
            }

            String text = textNode.asText();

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
