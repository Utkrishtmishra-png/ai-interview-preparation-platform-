package com.interviewprep.platform.controller;

import com.interviewprep.platform.dto.QuestionDtos.QuestionRequest;
import com.interviewprep.platform.dto.QuestionDtos.QuestionResponse;
import com.interviewprep.platform.entity.Question;
import com.interviewprep.platform.service.QuestionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
@Tag(name = "Questions", description = "Question bank management (read = any authenticated user, write = ADMIN only)")
public class QuestionController {

    private final QuestionService questionService;

    @GetMapping
    public ResponseEntity<List<QuestionResponse>> getAll(
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) Question.Difficulty difficulty) {

        List<Question> questions;
        if (topic != null && difficulty != null) {
            questions = questionService.findByTopicAndDifficulty(topic, difficulty);
        } else if (topic != null) {
            questions = questionService.findByTopic(topic);
        } else {
            questions = questionService.findAll();
        }

        return ResponseEntity.ok(questions.stream().map(QuestionResponse::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuestionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(QuestionResponse.from(questionService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<QuestionResponse> create(@Valid @RequestBody QuestionRequest request) {
        Question created = questionService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(QuestionResponse.from(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuestionResponse> update(@PathVariable Long id, @Valid @RequestBody QuestionRequest request) {
        return ResponseEntity.ok(QuestionResponse.from(questionService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        questionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
