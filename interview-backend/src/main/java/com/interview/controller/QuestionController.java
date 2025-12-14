package com.interview.controller;

import com.interview.dto.QuestionRequest;
import com.interview.dto.QuestionResponse;
import com.interview.service.QuestionService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/questions")
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://localhost:5173",
        "http://127.0.0.1:3000"
})
public class QuestionController {

    private static final Logger logger =
            LoggerFactory.getLogger(QuestionController.class);

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping("/generate")
    public ResponseEntity<QuestionResponse> generateQuestions(
            @Valid @RequestBody QuestionRequest request
    ) {

        logger.info(
                "Generate request: role={}, topic={}, difficulty={}",
                request.getJobRole(),
                request.getTopic(),
                request.getDifficulty()
        );

        QuestionResponse response =
                questionService.generateQuestions(request);

        logger.info(
                "Generated {} technical & {} behavioral questions",
                response.getTechnicalQuestions().size(),
                response.getBehavioralQuestions().size()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(
                Map.of("status", "Interview Question Generator API is running")
        );
    }
}
